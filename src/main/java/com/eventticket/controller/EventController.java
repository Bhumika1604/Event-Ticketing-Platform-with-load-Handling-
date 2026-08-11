package com.eventticket.controller;

import com.eventticket.entity.Event;
import com.eventticket.service.CategoryService;
import com.eventticket.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;
    private final CategoryService categoryService;

    @GetMapping("/events")
    public String browseEvents(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String keyword,
            Model model) {

        List<Event> events = eventService.search(categoryId, city, date, keyword);

        model.addAttribute("events", events);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("cities", eventService.findDistinctCities());
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("selectedCity", city);
        model.addAttribute("selectedDate", date);
        model.addAttribute("keyword", keyword);
        return "events";
    }

    @GetMapping("/events/{id}")
    public String eventDetails(@PathVariable Long id, Model model) {
        Event event = eventService.findById(id);
        model.addAttribute("event", event);
        return "event-details";
    }
}
