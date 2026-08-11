package com.eventticket.controller;

import com.eventticket.dto.EventDto;
import com.eventticket.entity.Event;
import com.eventticket.service.CategoryService;
import com.eventticket.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;

@Controller
@RequestMapping("/admin/events")
@RequiredArgsConstructor
public class AdminEventController {

    private final EventService eventService;
    private final CategoryService categoryService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("events", eventService.findAllForAdmin());
        return "admin/events";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        if (!model.containsAttribute("eventDto")) {
            EventDto dto = new EventDto();
            dto.setEventTime(LocalTime.of(18, 0));
            model.addAttribute("eventDto", dto);
        }
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("isEdit", false);
        return "admin/event-form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Event event = eventService.findById(id);
        EventDto dto = new EventDto();
        dto.setId(event.getId());
        dto.setTitle(event.getTitle());
        dto.setDescription(event.getDescription());
        dto.setCategoryId(event.getCategory().getId());
        dto.setVenue(event.getVenue());
        dto.setCity(event.getCity());
        dto.setEventDate(event.getEventDate());
        dto.setEventTime(event.getEventTime());
        dto.setPrice(event.getPrice());
        dto.setTotalTickets(event.getTotalTickets());
        dto.setImageUrl(event.getImageUrl());
        dto.setActive(event.isActive());

        model.addAttribute("eventDto", dto);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("isEdit", true);
        return "admin/event-form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("eventDto") EventDto dto, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("isEdit", dto.getId() != null);
            return "admin/event-form";
        }
        if (dto.getId() == null) {
            eventService.create(dto);
        } else {
            eventService.update(dto.getId(), dto);
        }
        return "redirect:/admin/events";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        eventService.delete(id);
        return "redirect:/admin/events";
    }
}
