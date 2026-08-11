package com.eventticket.controller;

import com.eventticket.entity.Booking;
import com.eventticket.entity.BookingStatus;
import com.eventticket.entity.Payment;
import com.eventticket.exception.PaymentProcessingException;
import com.eventticket.service.BookingService;
import com.eventticket.service.EmailService;
import com.eventticket.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final BookingService bookingService;
    private final EmailService emailService;

    @PostMapping("/payment/success")
    public String paymentSuccess(@RequestParam String razorpay_order_id,
                                  @RequestParam String razorpay_payment_id,
                                  @RequestParam String razorpay_signature,
                                  Model model) {
        try {
            Payment payment = paymentService.verifyAndCapture(razorpay_order_id, razorpay_payment_id, razorpay_signature);
            Booking booking = payment.getBooking();
            bookingService.confirmBooking(booking.getId());
            booking.setStatus(BookingStatus.CONFIRMED);
            emailService.sendBookingConfirmation(booking);

            model.addAttribute("booking", booking);
            model.addAttribute("payment", payment);
            return "payment-success";
        } catch (PaymentProcessingException ex) {
            paymentService.markFailed(razorpay_order_id);
            model.addAttribute("message", ex.getMessage());
            return "payment-failure";
        }
    }

    @PostMapping("/payment/failure")
    public String paymentFailure(@RequestParam(required = false) String razorpay_order_id,
                                  @RequestParam(required = false) String bookingId,
                                  Model model) {
        if (razorpay_order_id != null) {
            paymentService.markFailed(razorpay_order_id);
        }
        if (bookingId != null) {
            bookingService.failBooking(Long.parseLong(bookingId));
        }
        model.addAttribute("message", "Payment was not completed. Please try again.");
        return "payment-failure";
    }
}
