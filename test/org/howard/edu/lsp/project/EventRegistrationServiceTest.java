package org.howard.edu.lsp.project;

import static org.howard.edu.lsp.project.Role.ATTENDEE;
import static org.howard.edu.lsp.project.Role.ORGANIZER;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Verifies event management, attendee lookup, and registration rules. */
class EventRegistrationServiceTest {
    private static final Instant NOW = Instant.parse("2026-12-07T15:00:00Z");
    private static final Instant START = NOW.plusSeconds(3600);
    private final EventRegistrationService service =
            new EventRegistrationService(Clock.fixed(NOW, ZoneOffset.UTC));
    private final Event event = new Event("e1", "Campus Tour", "A guided walk", "Yard",
            START, 1, EventStatus.OPEN);
    private final Attendee first = new Attendee("a1", "Jordan", "Lee", "jordan@example.com");
    private final Attendee second = new Attendee("a2", "Taylor", "Diaz", "taylor@example.com");

    /** Verifies organizer authorization, lookup, and unique event identifiers. */
    @Test
    void createsAndRetrievesUniqueEvents() {
        assertThrows(RegistrationException.class, () -> service.createEvent(ATTENDEE, event));
        assertThrows(RegistrationException.class, () -> service.getEvent(event.id()));
        assertEquals(event, service.createEvent(ORGANIZER, event));
        assertThrows(RegistrationException.class, () -> service.createEvent(ORGANIZER, event));
        assertEquals(event, service.getEvent(event.id()));
    }

    /** Verifies unique attendee identifiers and retrieval. */
    @Test
    void createsAndRetrievesUniqueAttendees() {
        assertThrows(RegistrationException.class, () -> service.getAttendee(first.id()));
        assertEquals(first, service.createAttendee(first));
        assertThrows(RegistrationException.class, () -> service.createAttendee(first));
        assertEquals(first, service.getAttendee(first.id()));
    }

    /** Verifies that all editable details can change before the event. */
    @Test
    void updatesEventDetails() {
        service.createEvent(ORGANIZER, event);
        assertThrows(RegistrationException.class, () -> service.updateEvent(ATTENDEE, event.id(),
                "Workshop", "Practice", "Hall", START, 2));
        Event updated = service.updateEvent(ORGANIZER, event.id(), "Workshop",
                "Practice", "Hall", START.plusSeconds(60), 2);
        assertEquals(new Event(event.id(), "Workshop", "Practice", "Hall",
                START.plusSeconds(60), 2, EventStatus.OPEN), updated);
        assertEquals(updated, service.getEvent(event.id()));
    }

    /** Verifies the strict time boundary for changes. */
    @Test
    void rejectsUpdatesAtStart() {
        service.createEvent(ORGANIZER,
                new Event("same", "Meeting", "Discussion", "Hall", NOW, 1, EventStatus.OPEN));
        assertThrows(RegistrationException.class, () -> service.updateEvent(ORGANIZER, "same",
                "Revised", "Discussion", "Hall", START, 1));
        assertEquals(NOW, service.getEvent("same").startsAt());
    }

    /** Verifies that live registrations cannot be invalidated by a capacity reduction. */
    @Test
    void rejectsCapacityBelowActiveCount() {
        setUpRegistration();
        service.updateEvent(ORGANIZER, event.id(), event.name(), event.description(),
                event.location(), START, 2);
        service.register(event.id(), first.id());
        service.register(event.id(), second.id());
        assertThrows(RegistrationException.class, () -> service.updateEvent(ORGANIZER, event.id(),
                event.name(), event.description(), event.location(), START, 1));
        assertEquals(2, service.getEvent(event.id()).capacity());
    }

    /** Verifies the registration record and the two active-roster queries. */
    @Test
    void registersAndListsAttendance() {
        setUpRegistration();
        assertTrue(service.attendeesForEvent(event.id()).isEmpty());
        assertTrue(service.eventsForAttendee(first.id()).isEmpty());
        Registration registration = service.register(event.id(), first.id());
        assertNotNull(registration.id());
        assertEquals(event.id(), registration.eventId());
        assertEquals(first.id(), registration.attendeeId());
        assertEquals(NOW, registration.registeredAt());
        assertEquals(RegistrationStatus.ACTIVE, registration.status());
        assertEquals(List.of(first), service.attendeesForEvent(event.id()));
        assertEquals(List.of(event), service.eventsForAttendee(first.id()));
    }

    /** Verifies that missing records cannot create partial registrations. */
    @Test
    void rejectsUnknownRecords() {
        setUpRegistration();
        assertThrows(RegistrationException.class, () -> service.register("missing", first.id()));
        assertThrows(RegistrationException.class, () -> service.register(event.id(), "missing"));
        assertThrows(RegistrationException.class, () -> service.eventsForAttendee("missing"));
        assertThrows(RegistrationException.class, () -> service.attendeesForEvent("missing"));
        assertThrows(RegistrationException.class, () -> service.cancelRegistration(UUID.randomUUID()));
        assertTrue(service.attendeesForEvent(event.id()).isEmpty());
    }

    /** Verifies capacity, duplicate handling, and the release of a seat on cancellation. */
    @Test
    void releasesCapacityOnCancellation() {
        setUpRegistration();
        Registration registration = service.register(event.id(), first.id());
        assertThrows(RegistrationException.class, () -> service.register(event.id(), first.id()));
        assertThrows(RegistrationException.class, () -> service.register(event.id(), second.id()));
        Registration canceled = service.cancelRegistration(registration.id());
        assertEquals(RegistrationStatus.CANCELED, canceled.status());
        assertEquals(registration.registeredAt(), canceled.registeredAt());
        assertTrue(service.eventsForAttendee(first.id()).isEmpty());
        assertThrows(RegistrationException.class, () -> service.register(event.id(), first.id()));
        assertEquals(RegistrationStatus.ACTIVE, service.register(event.id(), second.id()).status());
        assertEquals(List.of(second), service.attendeesForEvent(event.id()));
    }

    /** Verifies closure preserves existing registrations and blocks new ones. */
    @Test
    void closesEvent() {
        setUpRegistration();
        service.register(event.id(), first.id());
        service.updateEvent(ORGANIZER, event.id(), event.name(), event.description(), event.location(),
                START, 2);
        assertThrows(RegistrationException.class, () -> service.closeEvent(ATTENDEE, event.id()));
        assertEquals(EventStatus.CLOSED, service.closeEvent(ORGANIZER, event.id()).status());
        assertThrows(RegistrationException.class, () -> service.register(event.id(), second.id()));
        assertEquals(List.of(first), service.attendeesForEvent(event.id()));
    }

    /** Verifies cancellation removes active registrations and prevents new ones. */
    @Test
    void cancelsEventAndItsRegistrations() {
        setUpRegistration();
        Registration registration = service.register(event.id(), first.id());
        assertThrows(RegistrationException.class, () -> service.cancelEvent(ATTENDEE, event.id()));
        assertEquals(EventStatus.CANCELED, service.cancelEvent(ORGANIZER, event.id()).status());
        assertThrows(RegistrationException.class, () -> service.register(event.id(), second.id()));
        assertThrows(RegistrationException.class, () -> service.closeEvent(ORGANIZER, event.id()));
        assertTrue(service.attendeesForEvent(event.id()).isEmpty());
        assertTrue(service.eventsForAttendee(first.id()).isEmpty());
        assertEquals(RegistrationStatus.CANCELED, service.cancelRegistration(registration.id()).status());
    }

    /** Verifies validation of incomplete records and invalid capacity. */
    @Test
    void rejectsInvalidRecords() {
        assertThrows(RegistrationException.class, () -> new Attendee("", "J", "Lee", "j@example.com"));
        assertThrows(RegistrationException.class,
                () -> new Event("x", "Tour", "A walk", "Yard", START, 0, EventStatus.OPEN));
    }

    /** Adds one event and two attendees for registration tests. */
    private void setUpRegistration() {
        service.createEvent(ORGANIZER, event);
        service.createAttendee(first);
        service.createAttendee(second);
    }
}
