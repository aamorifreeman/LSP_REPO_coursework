# Question 3 — Design justification

`ReservationRequest` groups request data in one object. Constructing it with all six values and exposing read-only access removes the need for callers to set public fields on `ReservationProcessor`. Each call gives the processor the request that belongs to that operation.

`ReservationProcessor` now coordinates the sequence, while `ReservationPricing` owns the calculation. A new hourly rate belongs in `FacilityRates`, and a new requester multiplier belongs in `RequesterDiscounts`. These changes can be made independently because the workflow asks pricing for a total through the same operation.

The processor receives a `ReservationRepository` and a `ReservationOutput` through their interfaces. `FileReservationRepository` keeps the original file representation, while `ConsoleReservationOutput` keeps the confirmation and notification messages. Storage and output can be replaced independently, and testing the workflow can use a repository and output implementation that record calls in memory.
