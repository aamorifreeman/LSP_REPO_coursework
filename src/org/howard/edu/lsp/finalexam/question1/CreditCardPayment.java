package org.howard.edu.lsp.finalexam.question1;

/** Processes payments made by Credit Card. */
final class CreditCardPayment implements PaymentStrategy {
    /** {@inheritDoc} */
    @Override
    public String processPayment(double amount) {
        return "Credit Card payment: $" + amount;
    }
}
