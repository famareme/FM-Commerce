package com.fmtech.fmcommerce.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class PaymentExceptionTest {

    @Test
    void shouldCreateExceptionWithMessage() {

        PaymentException exception =
                new PaymentException("Payment failed");

        assertEquals("Payment failed", exception.getMessage());
    }

    @Test
    void shouldCreateExceptionWithMessageAndCause() {

        RuntimeException cause = new RuntimeException("Stripe unavailable");

        PaymentException exception =
                new PaymentException("Payment failed", cause);

        assertEquals("Payment failed", exception.getMessage());
        assertSame(cause, exception.getCause());
    }
}