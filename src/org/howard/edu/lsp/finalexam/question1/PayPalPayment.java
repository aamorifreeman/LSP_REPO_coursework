package org.howard.edu.lsp.finalexam.question1;

/** Processes payments made by PayPal. */
final class PayPalPayment implements PaymentStrategy {
    /** {@inheritDoc} */
    @Override
    public String processPayment(double amount) {
        return "PayPal payment: $" + amount;
    }
}
