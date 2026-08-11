package com.eventticket.repository;

import com.eventticket.entity.Booking;
import com.eventticket.entity.BookingStatus;
import com.eventticket.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // @EntityGraph eagerly loads event, event.category and user in the same query as the
    // Booking rows themselves, so templates (dashboard, booking-history, admin/bookings,
    // ticket.html) can safely read booking.event.* / booking.user.* even though those
    // associations are mapped LAZY and open-in-view is disabled.
    @EntityGraph(attributePaths = {"event", "event.category", "user"})
    List<Booking> findByUserOrderByBookingDateDesc(User user);

    @EntityGraph(attributePaths = {"event", "event.category", "user"})
    Optional<Booking> findByBookingReference(String bookingReference);

    @EntityGraph(attributePaths = {"event", "event.category", "user"})
    List<Booking> findAllByOrderByBookingDateDesc();

    long countByStatus(BookingStatus status);
}
