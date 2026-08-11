package com.eventticket.controller;

import com.eventticket.entity.Booking;
import com.eventticket.entity.User;
import com.eventticket.security.UserPrincipal;
import com.eventticket.service.BookingService;
import com.eventticket.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final UserService userService;
    private final BookingService bookingService;

    @GetMapping("/dashboard")
    public String userDashboard(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        User user = userService.findById(principal.getId());
        List<Booking> bookings = bookingService.findByUser(user);

        long confirmedCount = bookings.stream().filter(b -> b.getStatus().name().equals("CONFIRMED")).count();

        model.addAttribute("user", user);
        model.addAttribute("bookings", bookings);
        model.addAttribute("confirmedCount", confirmedCount);
        model.addAttribute("totalBookings", bookings.size());
        return "dashboard";
    }

    @GetMapping("/dashboard/bookings")
    public String bookingHistory(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        User user = userService.findById(principal.getId());
        model.addAttribute("bookings", bookingService.findByUser(user));
        return "booking-history";
    }
}
