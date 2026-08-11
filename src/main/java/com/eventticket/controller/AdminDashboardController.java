package com.eventticket.controller;

import com.eventticket.entity.BookingStatus;
import com.eventticket.service.BookingService;
import com.eventticket.service.EventService;
import com.eventticket.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final EventService eventService;
    private final UserService userService;
    private final BookingService bookingService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalEvents", eventService.countActiveEvents());
        model.addAttribute("totalUsers", userService.countUsers());
        model.addAttribute("totalBookings", bookingService.findAll().size());
        model.addAttribute("confirmedBookings", bookingService.countByStatus(BookingStatus.CONFIRMED));
        model.addAttribute("pendingBookings", bookingService.countByStatus(BookingStatus.PENDING));
        model.addAttribute("cancelledBookings", bookingService.countByStatus(BookingStatus.CANCELLED));
        model.addAttribute("recentBookings", bookingService.findAll().stream().limit(10).toList());
        return "admin/dashboard";
    }
}
