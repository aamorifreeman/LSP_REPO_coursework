# Question 1 — Payment processing

## Part C.A — Pattern identification

The refactoring uses the Strategy pattern. `PaymentStrategy` defines the operation shared by `CreditCardPayment`, `PayPalPayment`, and `BankTransferPayment`. `PaymentProcessor` is the context. Its `setPaymentType` method looks up the selected strategy and stores it in `currentStrategy`. Its `processPayment` method delegates to that strategy after checking that one has been selected. Calling `setPaymentType` again changes the behavior of the same processor instance.

## Part C.B — Design justification

Strategy fits because each payment method performs the same operation with its own behavior, and the client can choose that behavior at runtime. In the original implementation, adding a payment method meant adding another branch to the method that processes every payment. Here each strategy owns its payment message and preserves the original amount formatting through string concatenation. The processor handles selection and delegation. A new method requires its own strategy and a map entry, so the existing strategies and the processing method can stay as written.

## Part D — Requirements evolution

Add `ApplePayPayment.java` and `GooglePayPayment.java` in the same package. Each class would implement `PaymentStrategy` and define its own `processPayment(double amount)` behavior. Add `APPLE_PAY` and `GOOGLE_PAY` entries to `PaymentProcessor.STRATEGIES` and update the Javadoc for `setPaymentType` to list both identifiers. The existing lookup would accept those identifiers case-insensitively. The strategy interface, existing strategy classes, and bodies of both processor methods would stay as written. Add tests for the new messages and for switching to the new methods on an existing processor.
