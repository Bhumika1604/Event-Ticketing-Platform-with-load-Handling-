package com.eventticket.service.impl;

import com.eventticket.config.CacheConfig;
import com.eventticket.dto.EventDto;
import com.eventticket.entity.Category;
import com.eventticket.entity.Event;
import com.eventticket.exception.ResourceNotFoundException;
import com.eventticket.repository.EventRepository;
import com.eventticket.service.CategoryService;
import com.eventticket.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final CategoryService categoryService;

    @Override
    @Cacheable(CacheConfig.EVENTS_CACHE)
    public List<Event> findAllActive() {
        return eventRepository.findByActiveTrueOrderByEventDateAsc();
    }

    @Override
    public List<Event> findAllForAdmin() {
        return eventRepository.findAllWithCategory();
    }

    @Override
    @Cacheable(value = CacheConfig.EVENT_DETAIL_CACHE, key = "#id")
    public Event findById(Long id) {
        return eventRepository.findByIdWithCategory(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
    }

    @Override
    public List<Event> search(Long categoryId, String city, LocalDate date, String keyword) {
        String normalizedCity = (city == null || city.isBlank()) ? null : city.trim();
        String normalizedKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        return eventRepository.searchEvents(categoryId, normalizedCity, date, normalizedKeyword);
    }

    @Override
    public List<String> findDistinctCities() {
        return eventRepository.findDistinctCities();
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.EVENTS_CACHE, allEntries = true)
    public Event create(EventDto dto) {
        Category category = categoryService.findById(dto.getCategoryId());
        Event event = Event.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .category(category)
                .venue(dto.getVenue())
                .city(dto.getCity())
                .eventDate(dto.getEventDate())
                .eventTime(dto.getEventTime())
                .price(dto.getPrice())
                .totalTickets(dto.getTotalTickets())
                .availableTickets(dto.getTotalTickets())
                .imageUrl(dto.getImageUrl())
                .active(dto.isActive())
                .build();
        return eventRepository.save(event);
    }

    @Override
    @Transactional
    @CacheEvict(value = {CacheConfig.EVENTS_CACHE, CacheConfig.EVENT_DETAIL_CACHE}, allEntries = true)
    public Event update(Long id, EventDto dto) {
        Event event = findById(id);
        Category category = categoryService.findById(dto.getCategoryId());

        int ticketDelta = dto.getTotalTickets() - event.getTotalTickets();

        event.setTitle(dto.getTitle());
        event.setDescription(dto.getDescription());
        event.setCategory(category);
        event.setVenue(dto.getVenue());
        event.setCity(dto.getCity());
        event.setEventDate(dto.getEventDate());
        event.setEventTime(dto.getEventTime());
        event.setPrice(dto.getPrice());
        event.setTotalTickets(dto.getTotalTickets());
        event.setAvailableTickets(Math.max(0, event.getAvailableTickets() + ticketDelta));
        event.setImageUrl(dto.getImageUrl());
        event.setActive(dto.isActive());

        return eventRepository.save(event);
    }

    @Override
    @Transactional
    @CacheEvict(value = {CacheConfig.EVENTS_CACHE, CacheConfig.EVENT_DETAIL_CACHE}, allEntries = true)
    public void delete(Long id) {
        Event event = findById(id);
        eventRepository.delete(event);
    }

    @Override
    public long countActiveEvents() {
        return eventRepository.countByActiveTrue();
    }
}
