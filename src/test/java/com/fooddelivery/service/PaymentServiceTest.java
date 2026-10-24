package com.fooddelivery.service;

import com.fooddelivery.domain.Payment;
import com.fooddelivery.domain.PaymentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    static {
        System.setProperty("net.bytebuddy.experimental", "true");
    }

    private PaymentService paymentService;

    @Mock
    private PaymentService mockPaymentService;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentService();
    }

    @Test
    @DisplayName("US4.4 - Process valid cash payment successfully")
    void testProcessValidCashPayment() {
        Payment payment = paymentService.processPayment(101L, 50.0, "CASH");

        assertNotNull(payment);
        assertEquals(50.0, payment.getAmount());
        assertEquals("CASH", payment.getPaymentMethod());
        assertEquals(PaymentStatus.PAID, payment.getStatus()); // التأكد من تسجيل الحالة
    }

    @Test
    @DisplayName("US4.4 - Reject invalid payment amount (zero or negative)")
    void testRejectInvalidAmount() {
        assertThrows(IllegalArgumentException.class, () -> {
            paymentService.processPayment(101L, -10.0, "CASH");
        });

        assertThrows(IllegalArgumentException.class, () -> {
            paymentService.processPayment(101L, 0.0, "CASH");
        });
    }

    @Test
    @DisplayName("US4.4 - Reject unsupported payment method")
    void testRejectUnsupportedPaymentMethod() {
        assertThrows(IllegalArgumentException.class, () -> {
            paymentService.processPayment(101L, 50.0, "CREDIT_CARD");
        });
    }

    @Test
    @DisplayName("US4.4 - Process existing payment object updates status")
    void testProcessExistingPaymentObject() {
        Payment validPayment = new Payment(1L, 101L, 35.0, "CASH");
        boolean success = paymentService.processExistingPayment(validPayment);

        assertTrue(success);
        assertEquals(PaymentStatus.PAID, validPayment.getStatus());

        Payment invalidPayment = new Payment(2L, 101L, -5.0, "CASH");
        boolean failed = paymentService.processExistingPayment(invalidPayment);

        assertFalse(failed);
        assertEquals(PaymentStatus.FAILED, invalidPayment.getStatus());
    }

    @Test
    @DisplayName("US4.4 - Mocking payment service using Mockito (PDF Requirement page 6)")
    void testMockPaymentService() {
        Payment mockPayment = new Payment(99L, 202L, 75.0, "CASH");
        mockPayment.setStatus(PaymentStatus.PAID);

        when(mockPaymentService.processPayment(202L, 75.0, "CASH")).thenReturn(mockPayment);

        Payment result = mockPaymentService.processPayment(202L, 75.0, "CASH");

        assertNotNull(result);
        assertEquals(PaymentStatus.PAID, result.getStatus());
        verify(mockPaymentService, times(1)).processPayment(202L, 75.0, "CASH");
    }
}