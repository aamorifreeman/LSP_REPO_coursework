# Question 3 — CRC cards

**Class:** ReservationRequest\
**Responsibilities:** Hold the requester name and email, facility name and type, requester type, and requested hours. Accept those values at construction and expose read-only access.\
**Collaborators:** None.

**Class:** ReservationProcessor\
**Responsibilities:** Accept a request and coordinate pricing, confirmation display, storage, simulated notification, and timestamp display in that order. When an append raises an I/O error, pass it to the output collaborator and continue the remaining steps.\
**Collaborators:** ReservationRequest, ReservationPricing, ReservationRepository, ReservationOutput.

**Class:** ReservationPricing\
**Responsibilities:** Multiply the facility's hourly rate by the requested hours and apply the requester discount.\
**Collaborators:** ReservationRequest, FacilityRates, RequesterDiscounts.

**Class:** FacilityRates\
**Responsibilities:** Map facility types to their hourly rates. Classroom costs $50, conference room costs $100, and auditorium costs $250. Reject an unsupported facility type.\
**Collaborators:** None.

**Class:** RequesterDiscounts\
**Responsibilities:** Supply the price multiplier for each requester type. Use 0.50 for students, 0.75 for faculty, and 1.00 for other types.\
**Collaborators:** None.

**Class:** ReservationRepository (interface)\
**Responsibilities:** Define the operation to append a reservation request and its calculated total, with I/O failures reported to the caller.\
**Collaborators:** ReservationRequest.

**Class:** FileReservationRepository\
**Responsibilities:** Implement the repository by appending requester name, facility name, hours, and total as a comma-separated line in `reservations.txt`.\
**Collaborators:** ReservationRepository, ReservationRequest.

**Class:** ReservationOutput (interface)\
**Responsibilities:** Define operations to display the confirmation, report storage errors, report the simulated notification, and display the processed timestamp.\
**Collaborators:** ReservationRequest.

**Class:** ConsoleReservationOutput\
**Responsibilities:** Implement the output operations using the existing console messages, including the confirmation details, notification recipient, and current local timestamp. Report any storage error as a stack trace.\
**Collaborators:** ReservationOutput, ReservationRequest.
