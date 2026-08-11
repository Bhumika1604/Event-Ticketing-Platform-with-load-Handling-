package com.eventticket.controller;

import com.eventticket.entity.Booking;
import com.eventticket.entity.BookingStatus;
import com.eventticket.entity.Event;
import com.eventticket.entity.Payment;
import com.eventticket.entity.User;
import com.eventticket.exception.ResourceNotFoundException;
import com.eventticket.security.UserPrincipal;
import com.eventticket.service.BookingService;
import com.eventticket.service.EventService;
import com.eventticket.service.PaymentService;
import com.eventticket.service.UserService;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class BookingController {

    private final EventService eventService;
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final UserService userService;

    @GetMapping("/booking/new/{eventId}")
    public String bookingPage(@PathVariable Long eventId, Model model) {
        Event event = eventService.findById(eventId);
        model.addAttribute("event", event);
        return "book-ticket";
    }

    @PostMapping("/booking/create")
    public String createBooking(@RequestParam Long eventId,
                                 @RequestParam @Min(1) Integer quantity,
                                 @AuthenticationPrincipal UserPrincipal principal,
                                 Model model) {
        User user = userService.findById(principal.getId());
        Booking booking = bookingService.createPendingBooking(eventId, quantity, user);
        Payment payment = paymentService.createOrder(booking);

        model.addAttribute("booking", booking);
        model.addAttribute("payment", payment);
        model.addAttribute("checkoutOptions", paymentService.buildCheckoutOptions(booking, payment));
        return "payment-checkout";
    }

    @GetMapping("/booking/ticket/{reference}")
    public String downloadTicket(@PathVariable String reference,
                                  @AuthenticationPrincipal UserPrincipal principal,
                                  Model model) {
        Booking booking = bookingService.findByReference(reference);

        boolean isOwner = booking.getUser().getId().equals(principal.getId());
        boolean isAdmin = principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isOwner && !isAdmin) {
            throw new ResourceNotFoundException("Ticket not found");
        }
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new ResourceNotFoundException(
                    "Ticket is only available for confirmed bookings");
        }

        model.addAttribute("booking", booking);
        return "ticket";
    }
}
