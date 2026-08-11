package com.eventticket.repository;

import com.eventticket.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);
    Optional<Payment> findByBookingId(Long bookingId);

    // Eagerly fetches booking -> user and booking -> event -> category in the SAME query,
    // so the Payment/Booking/Event/User graph is fully initialized before the surrounding
    // @Transactional method returns. Without this, Payment.booking / Booking.event /
    // Booking.user (all lazy) would try to lazy-load AFTER the transaction/session has
    // already closed (spring.jpa.open-in-view=false), causing a LazyInitializationException
    // — which is exactly what was surfacing as "TemplateInputException while parsing
    // payment-success.html" / the generic error page on /payment/success.
    @Query("SELECT p FROM Payment p " +
           "JOIN FETCH p.booking b " +
           "JOIN FETCH b.user " +
           "JOIN FETCH b.event e " +
           "JOIN FETCH e.category " +
           "WHERE p.razorpayOrderId = :orderId")
    Optional<Payment> findByRazorpayOrderIdWithBookingDetails(@Param("orderId") String orderId);
}
