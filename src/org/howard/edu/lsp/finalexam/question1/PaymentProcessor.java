package org.howard.edu.lsp.finalexam.question1;

import java.util.Locale;
import java.util.Map;

/** Processes payments using the currently selected payment strategy. */
public class PaymentProcessor {
    private static final Map<String, PaymentStrategy> STRATEGIES = Map.of(
            "CREDIT", new CreditCardPayment(),
            "PAYPAL", new PayPalPayment(),
            "BANK", new BankTransferPayment()
    );

    private PaymentStrategy currentStrategy;

    /** Creates a processor with no payment type selected. */
    public PaymentProcessor() {
    }

    /**
     * Selects the payment method for subsequent payments.
     *
     * @param paymentType a case-insensitive CREDIT, PAYPAL, or BANK identifier
     * @throws IllegalArgumentException if the payment type is unsupported
     */
    public void setPaymentType(String paymentType) {
        PaymentStrategy strategy = paymentType == null
                ? null
                : STRATEGIES.get(paymentType.toUpperCase(Locale.ROOT));
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported payment type");
        }
        currentStrategy = strategy;
    }

    /**
     * Processes an amount using the selected payment method.
     *
     * @param amount the payment amount
     * @return the payment message
     * @throws IllegalStateException if no payment type has been selected
     */
    public String processPayment(double amount) {
        if (currentStrategy == null) {
            throw new IllegalStateException("No payment type selected");
        }
        return currentStrategy.processPayment(amount);
    }
}
