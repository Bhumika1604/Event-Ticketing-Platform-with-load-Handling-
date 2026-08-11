package com.eventticket.service;

import com.eventticket.dto.EventDto;
import com.eventticket.entity.Event;

import java.time.LocalDate;
import java.util.List;

public interface EventService {
    List<Event> findAllActive();
    List<Event> findAllForAdmin();
    Event findById(Long id);
    List<Event> search(Long categoryId, String city, LocalDate date, String keyword);
    List<String> findDistinctCities();
    Event create(EventDto dto);
    Event update(Long id, EventDto dto);
    void delete(Long id);
    long countActiveEvents();
}
