package com.eventticket.repository;

import com.eventticket.entity.Event;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EventRepository extends JpaRepository<Event, Long> {

    @EntityGraph(attributePaths = {"category"})
    List<Event> findByActiveTrueOrderByEventDateAsc();

    @EntityGraph(attributePaths = {"category"})
    @Query("SELECT e FROM Event e WHERE e.active = true " +
           "AND (:categoryId IS NULL OR e.category.id = :categoryId) " +
           "AND (:city IS NULL OR LOWER(e.city) = LOWER(:city)) " +
           "AND (:date IS NULL OR e.eventDate = :date) " +
           "AND (:keyword IS NULL OR LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY e.eventDate ASC")
    List<Event> searchEvents(@Param("categoryId") Long categoryId,
                              @Param("city") String city,
                              @Param("date") LocalDate date,
                              @Param("keyword") String keyword);

    // Used by EventService.findById() — the single-event page (event-details.html,
    // book-ticket.html, payment-checkout.html) reads event.category.name, so category
    // must be loaded eagerly here too.
    @EntityGraph(attributePaths = {"category"})
    @Query("SELECT e FROM Event e WHERE e.id = :id")
    Optional<Event> findByIdWithCategory(@Param("id") Long id);

    @EntityGraph(attributePaths = {"category"})
    @Query("SELECT e FROM Event e")
    List<Event> findAllWithCategory();

    // Pessimistic write lock to prevent overselling during concurrent booking.
    // (Intentionally does NOT fetch category — this is only used internally during
    // booking/seat-decrement, never rendered directly to a template.)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Event e WHERE e.id = :id")
    Optional<Event> findByIdForUpdate(@Param("id") Long id);

    @Query("SELECT DISTINCT e.city FROM Event e WHERE e.active = true ORDER BY e.city")
    List<String> findDistinctCities();

    long countByActiveTrue();
}
