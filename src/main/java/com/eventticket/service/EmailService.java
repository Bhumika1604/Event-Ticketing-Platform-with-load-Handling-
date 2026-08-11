package com.eventticket.service;

import com.eventticket.entity.Booking;

public interface EmailService {
    void sendBookingConfirmation(Booking booking);
}
