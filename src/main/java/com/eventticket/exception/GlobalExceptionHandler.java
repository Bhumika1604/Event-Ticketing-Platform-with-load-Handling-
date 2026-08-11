package com.eventticket.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ModelAndView handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        log.warn("Resource not found: {}", ex.getMessage());
        ModelAndView mv = new ModelAndView("error/404");
        mv.addObject("message", ex.getMessage());
        return mv;
    }

    @ExceptionHandler(InsufficientTicketsException.class)
    public ModelAndView handleInsufficientTickets(InsufficientTicketsException ex) {
        log.warn("Insufficient tickets: {}", ex.getMessage());
        ModelAndView mv = new ModelAndView("error/booking-error");
        mv.addObject("message", ex.getMessage());
        return mv;
    }

    @ExceptionHandler({OptimisticLockingFailureException.class, ObjectOptimisticLockingFailureException.class})
    public ModelAndView handleOptimisticLock(Exception ex) {
        log.warn("Optimistic locking conflict: {}", ex.getMessage());
        ModelAndView mv = new ModelAndView("error/booking-error");
        mv.addObject("message", "This event was just updated by someone else. Please try booking again.");
        return mv;
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ModelAndView handleDuplicate(DuplicateResourceException ex) {
        ModelAndView mv = new ModelAndView("error/generic-error");
        mv.addObject("message", ex.getMessage());
        return mv;
    }

    @ExceptionHandler(PaymentProcessingException.class)
    public ModelAndView handlePaymentError(PaymentProcessingException ex) {
        log.error("Payment processing error: {}", ex.getMessage());
        ModelAndView mv = new ModelAndView("payment-failure");
        mv.addObject("message", ex.getMessage());
        return mv;
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleGeneric(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception at {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        ModelAndView mv = new ModelAndView("error/generic-error");
        mv.addObject("message", "Something went wrong. Please try again later.");
        return mv;
    }
}
