package com.eventticket.service;

import com.eventticket.entity.Booking;
import com.eventticket.entity.Payment;

import java.util.Map;

public interface PaymentService {
    Payment createOrder(Booking booking);
    Payment verifyAndCapture(String razorpayOrderId, String razorpayPaymentId, String razorpaySignature);
    Payment markFailed(String razorpayOrderId);
    Map<String, Object> buildCheckoutOptions(Booking booking, Payment payment);
}
