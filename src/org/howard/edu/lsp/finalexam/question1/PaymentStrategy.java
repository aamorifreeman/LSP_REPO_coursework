package org.howard.edu.lsp.finalexam.question1;

/** Defines how a single payment method processes an amount. */
interface PaymentStrategy {
    /**
     * Processes an amount using this payment method.
     *
     * @param amount the payment amount
     * @return the payment message
     */
    String processPayment(double amount);
}
