package com.eventticket.service;

import com.eventticket.entity.Booking;
import com.eventticket.entity.User;

import java.util.List;

public interface BookingService {
    Booking createPendingBooking(Long eventId, Integer quantity, User user);
    Booking findByReference(String reference);
    Booking findById(Long id);
    List<Booking> findByUser(User user);
    List<Booking> findAll();
    void confirmBooking(Long bookingId);
    void failBooking(Long bookingId);
    long countByStatus(com.eventticket.entity.BookingStatus status);
}
