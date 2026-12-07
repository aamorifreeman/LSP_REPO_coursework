package org.howard.edu.lsp.finalexam.question1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Verifies payment messages, runtime switching, and invalid operations. */
public class PaymentProcessorTest {
    private PaymentProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new PaymentProcessor();
    }

    /** Verifies the message for a $100.0 Credit Card payment. */
    @Test
    void testCreditCardPayment() {
        processor.setPaymentType("CREDIT");
        assertEquals("Credit Card payment: $100.0", processor.processPayment(100.0));
    }

    /** Verifies the message for a $50.5 PayPal payment. */
    @Test
    void testPayPalPayment() {
        processor.setPaymentType("PAYPAL");
        assertEquals("PayPal payment: $50.5", processor.processPayment(50.5));
    }

    /** Verifies the message for a $250.0 Bank Transfer payment. */
    @Test
    void testBankTransferPayment() {
        processor.setPaymentType("BANK");
        assertEquals("Bank Transfer payment: $250.0", processor.processPayment(250.0));
    }

    /** Verifies that one processor can switch among all three methods. */
    @Test
    void testSwitchingPaymentTypes() {
        processor.setPaymentType("CREDIT");
        assertEquals("Credit Card payment: $100.0", processor.processPayment(100.0));
        processor.setPaymentType("PAYPAL");
        assertEquals("PayPal payment: $100.0", processor.processPayment(100.0));
        processor.setPaymentType("BANK");
        assertEquals("Bank Transfer payment: $100.0", processor.processPayment(100.0));
    }

    /** Verifies that one processor can return to a previously selected method. */
    @Test
    void testSwitchBackToOriginalPaymentType() {
        processor.setPaymentType("CREDIT");
        assertEquals("Credit Card payment: $200.0", processor.processPayment(200.0));
        processor.setPaymentType("PAYPAL");
        assertEquals("PayPal payment: $200.0", processor.processPayment(200.0));
        processor.setPaymentType("CREDIT");
        assertEquals("Credit Card payment: $200.0", processor.processPayment(200.0));
    }

    /** Verifies the original messages for zero and negative amounts. */
    @Test
    void testZeroAndNegativeAmounts() {
        processor.setPaymentType("CREDIT");
        assertEquals("Credit Card payment: $0.0", processor.processPayment(0.0));
        processor.setPaymentType("PAYPAL");
        assertEquals("PayPal payment: $-10.0", processor.processPayment(-10.0));
    }

    /** Verifies that a lowercase payment type is accepted. */
    @Test
    void testCaseInsensitivePaymentType() {
        processor.setPaymentType("credit");
        assertEquals("Credit Card payment: $100.0", processor.processPayment(100.0));
    }

    /** Verifies the exception and message for an unsupported payment type. */
    @Test
    void testUnsupportedPaymentType() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class, () -> processor.setPaymentType("CASH"));
        assertEquals("Unsupported payment type", exception.getMessage());
    }

    /** Verifies that a payment requires a selected method. */
    @Test
    void testPaymentWithoutSelectingType() {
        assertThrows(IllegalStateException.class, () -> processor.processPayment(100.0));
    }
}
