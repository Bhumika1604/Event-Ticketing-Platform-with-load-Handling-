package com.eventticket.controller;

import com.eventticket.entity.Event;
import com.eventticket.service.CategoryService;
import com.eventticket.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final EventService eventService;
    private final CategoryService categoryService;

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        List<Event> events = eventService.findAllActive();
        List<Event> featured = events.stream().limit(6).toList();
        model.addAttribute("featuredEvents", featured);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("totalEvents", eventService.countActiveEvents());
        return "index";
    }
}
