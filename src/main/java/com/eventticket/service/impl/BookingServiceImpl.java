package com.eventticket.service.impl;

import com.eventticket.config.CacheConfig;
import com.eventticket.entity.*;
import com.eventticket.exception.InsufficientTicketsException;
import com.eventticket.exception.ResourceNotFoundException;
import com.eventticket.repository.BookingRepository;
import com.eventticket.repository.EventRepository;
import com.eventticket.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Thread-safe booking service.
 * Uses a PESSIMISTIC_WRITE row lock on the Event row (SELECT ... FOR UPDATE)
 * so that concurrent booking requests for the same event are serialized at
 * the database level, preventing overselling. The Event entity additionally
 * carries an @Version column as an optimistic-locking safety net for any
 * update path that bypasses the locked read.
 */
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingServiceImpl.class);

    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, isolation = Isolation.READ_COMMITTED)
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.EVENTS_CACHE, allEntries = true),
            @CacheEvict(value = CacheConfig.EVENT_DETAIL_CACHE, allEntries = true)
    })
    public synchronized Booking createPendingBooking(Long eventId, Integer quantity, User user) {
        // Pessimistic row lock: blocks other transactions from reading/writing this row until commit
        Event event = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + eventId));

        if (!event.isActive()) {
            throw new InsufficientTicketsException("This event is no longer active.");
        }

        if (event.getAvailableTickets() < quantity) {
            throw new InsufficientTicketsException(
                    "Only " + event.getAvailableTickets() + " ticket(s) left for " + event.getTitle());
        }

        // Decrement available tickets while holding the lock - prevents overselling
        event.setAvailableTickets(event.getAvailableTickets() - quantity);
        eventRepository.save(event);

        BigDecimal totalAmount = event.getPrice().multiply(BigDecimal.valueOf(quantity));

        Booking booking = Booking.builder()
                .bookingReference(generateReference())
                .user(user)
                .event(event)
                .quantity(quantity)
                .totalAmount(totalAmount)
                .status(BookingStatus.PENDING)
                .build();

        Booking saved = bookingRepository.save(booking);
        log.info("Pending booking {} created for event {} qty {}", saved.getBookingReference(), event.getTitle(), quantity);
        return saved;
    }

    @Override
    public Booking findByReference(String reference) {
        return bookingRepository.findByBookingReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + reference));
    }

    @Override
    public Booking findById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
    }

    @Override
    public List<Booking> findByUser(User user) {
        return bookingRepository.findByUserOrderByBookingDateDesc(user);
    }

    @Override
    public List<Booking> findAll() {
        return bookingRepository.findAllByOrderByBookingDateDesc();
    }

    @Override
    @Transactional
    public void confirmBooking(Long bookingId) {
        Booking booking = findById(bookingId);
        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = CacheConfig.EVENTS_CACHE, allEntries = true),
            @CacheEvict(value = CacheConfig.EVENT_DETAIL_CACHE, allEntries = true)
    })
    public void failBooking(Long bookingId) {
        Booking booking = findById(bookingId);
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            return;
        }
        booking.setStatus(BookingStatus.FAILED);
        bookingRepository.save(booking);

        // Release the tickets back to the pool since payment failed
        Event event = eventRepository.findByIdForUpdate(booking.getEvent().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
        event.setAvailableTickets(event.getAvailableTickets() + booking.getQuantity());
        eventRepository.save(event);
    }

    @Override
    public long countByStatus(BookingStatus status) {
        return bookingRepository.countByStatus(status);
    }

    private String generateReference() {
        return "EVT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase() + "-" + System.currentTimeMillis() % 10000;
    }
}
