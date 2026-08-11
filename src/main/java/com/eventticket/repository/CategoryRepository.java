package com.eventticket.repository;

import com.eventticket.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);

    // Used by the admin categories page, which displays each category's event count
    // (cat.events.size() in the template). Category.events is a LAZY collection, so it
    // must be fetched eagerly here — otherwise reading its size during template
    // rendering throws LazyInitializationException (open-in-view is disabled).
    @Query("SELECT DISTINCT c FROM Category c LEFT JOIN FETCH c.events")
    List<Category> findAllWithEvents();
}
