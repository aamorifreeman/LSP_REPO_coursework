package org.howard.edu.lsp.finalexam.question1;

/** Processes payments made by Bank Transfer. */
final class BankTransferPayment implements PaymentStrategy {
    /** {@inheritDoc} */
    @Override
    public String processPayment(double amount) {
        return "Bank Transfer payment: $" + amount;
    }
}
