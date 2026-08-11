package com.eventticket.service.impl;

import com.eventticket.entity.Booking;
import com.eventticket.entity.Payment;
import com.eventticket.entity.PaymentStatus;
import com.eventticket.exception.ResourceNotFoundException;
import com.eventticket.repository.PaymentRepository;
import com.eventticket.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * SIMULATED payment service — no real payment gateway is contacted.
 *
 * This implementation was changed from a live Razorpay REST integration to a fully
 * offline simulation for coursework/demo purposes:
 *   - createOrder() generates a local fake order id instead of calling Razorpay's API.
 *   - verifyAndCapture() always succeeds (no HMAC signature check against a real secret,
 *     because there is no real secret / real gateway involved anymore).
 *   - No network calls are made anywhere in this class.
 *
 * The public method signatures are unchanged on purpose, so PaymentController,
 * BookingController and every Thymeleaf template that calls into this service
 * keep working without any changes.
 */
@Service
public class PaymentServiceImpl implements PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);

    private final PaymentRepository paymentRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    @Transactional
    public Payment createOrder(Booking booking) {
        // No external API call — generate a local simulated order reference.
        String orderId = "SIM_ORDER_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();

        Payment payment = Payment.builder()
                .booking(booking)
                .amount(booking.getTotalAmount())
                .razorpayOrderId(orderId)
                .status(PaymentStatus.CREATED)
                .build();

        log.info("Simulated payment order created: {} for booking {}", orderId, booking.getBookingReference());
        return paymentRepository.save(payment);
    }

    @Override
    @Transactional
    public Payment verifyAndCapture(String razorpayOrderId, String razorpayPaymentId, String razorpaySignature) {
        // Fetch-joined lookup: loads booking + user + event + category eagerly, in this
        // same transaction, so the returned Payment can be safely read (including
        // payment.getBooking().getEvent()... etc.) after this method returns — even
        // though open-in-view is disabled and those associations are mapped LAZY.
        Payment payment = paymentRepository.findByRazorpayOrderIdWithBookingDetails(razorpayOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for order: " + razorpayOrderId));

        // Simulation mode: every payment that reaches this point is treated as successful.
        // (In the real Razorpay integration this method verified an HMAC signature; that
        // check has been intentionally removed since there is no real gateway anymore.)
        payment.setRazorpayPaymentId(razorpayPaymentId);
        payment.setRazorpaySignature(razorpaySignature);
        payment.setMethod("SIMULATED");
        payment.setStatus(PaymentStatus.SUCCESS);

        log.info("Simulated payment {} marked SUCCESS for order {}", razorpayPaymentId, razorpayOrderId);
        return paymentRepository.save(payment);
    }

    @Override
    @Transactional
    public Payment markFailed(String razorpayOrderId) {
        Payment payment = paymentRepository.findByRazorpayOrderId(razorpayOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for order: " + razorpayOrderId));
        payment.setStatus(PaymentStatus.FAILED);
        log.info("Simulated payment marked FAILED for order {}", razorpayOrderId);
        return paymentRepository.save(payment);
    }

    @Override
    public Map<String, Object> buildCheckoutOptions(Booking booking, Payment payment) {
        // Kept only to feed display values (amount, order id, etc.) to the checkout page.
        // No Razorpay key or gateway is involved — nothing here triggers a network call.
        Map<String, Object> options = new HashMap<>();
        options.put("amount", payment.getAmount().multiply(BigDecimal.valueOf(100)).intValue());
        options.put("currency", "INR");
        options.put("name", "Event Ticketing System (Simulated Payment)");
        options.put("description", "Booking " + booking.getBookingReference());
        options.put("order_id", payment.getRazorpayOrderId());
        options.put("prefill_name", booking.getUser().getName());
        options.put("prefill_email", booking.getUser().getEmail());
        options.put("prefill_contact", booking.getUser().getPhone());
        return options;
    }
}
