package com.eventticket.service.impl;

import com.eventticket.entity.Booking;
import com.eventticket.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final JavaMailSender mailSender;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    @Async
    public void sendBookingConfirmation(Booking booking) {
        if (!mailEnabled) {
            log.info("Email sending disabled (app.mail.enabled=false). Skipping confirmation email for booking {}",
                    booking.getBookingReference());
            return;
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(booking.getUser().getEmail());
            helper.setSubject("Booking Confirmed - " + booking.getBookingReference());

            String html = buildEmailBody(booking);
            helper.setText(html, true);

            mailSender.send(message);
            log.info("Confirmation email sent for booking {}", booking.getBookingReference());
        } catch (MessagingException e) {
            log.error("Failed to send confirmation email for booking {}: {}", booking.getBookingReference(), e.getMessage());
        }
    }

    private String buildEmailBody(Booking booking) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy");
        return "<div style='font-family:Arial,sans-serif;max-width:600px;margin:auto;'>" +
                "<h2 style='color:#7c3aed;'>Booking Confirmed!</h2>" +
                "<p>Hi " + booking.getUser().getName() + ",</p>" +
                "<p>Your booking for <strong>" + booking.getEvent().getTitle() + "</strong> is confirmed.</p>" +
                "<table style='width:100%;border-collapse:collapse;'>" +
                "<tr><td style='padding:8px;'><strong>Booking Reference:</strong></td><td style='padding:8px;'>" + booking.getBookingReference() + "</td></tr>" +
                "<tr><td style='padding:8px;'><strong>Venue:</strong></td><td style='padding:8px;'>" + booking.getEvent().getVenue() + ", " + booking.getEvent().getCity() + "</td></tr>" +
                "<tr><td style='padding:8px;'><strong>Date:</strong></td><td style='padding:8px;'>" + booking.getEvent().getEventDate().format(fmt) + "</td></tr>" +
                "<tr><td style='padding:8px;'><strong>Tickets:</strong></td><td style='padding:8px;'>" + booking.getQuantity() + "</td></tr>" +
                "<tr><td style='padding:8px;'><strong>Total Paid:</strong></td><td style='padding:8px;'>Rs. " + booking.getTotalAmount() + "</td></tr>" +
                "</table>" +
                "<p style='margin-top:20px;'>Thank you for booking with Event Ticketing System!</p>" +
                "</div>";
    }
}
