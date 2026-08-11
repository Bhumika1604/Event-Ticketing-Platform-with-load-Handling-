package com.eventticket.controller;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class StaticPageController {

    @GetMapping("/contact")
    public String contactForm(Model model) {
        if (!model.containsAttribute("contactMessage")) {
            model.addAttribute("contactMessage", new ContactMessage());
        }
        return "contact";
    }

    @PostMapping("/contact")
    public String submitContact(@ModelAttribute ContactMessage contactMessage, Model model) {
        // In a production system this would persist the message or send it via email/queue.
        model.addAttribute("success", true);
        model.addAttribute("contactMessage", new ContactMessage());
        return "contact";
    }

    @Data
    public static class ContactMessage {
        @NotBlank
        private String name;
        @NotBlank
        private String email;
        private String subject;
        private String message;
    }
}
