package org.howard.edu.lsp.project;

import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** Manages events, attendees, and registrations for one in-memory application instance. */
public final class EventRegistrationService {
    private final Clock clock;
    private final Map<String, Event> events = new LinkedHashMap<>();
    private final Map<String, Attendee> attendees = new LinkedHashMap<>();
    private final Map<UUID, Registration> registrations = new LinkedHashMap<>();

    /** Creates a service using the system UTC clock. */
    public EventRegistrationService() {
        this(Clock.systemUTC());
    }

    /**
     * Creates a service with a supplied clock for domain time checks.
     * @param clock clock used for date checks and timestamps
     */
    public EventRegistrationService(Clock clock) {
        this.clock = Objects.requireNonNull(clock);
    }

    /**
     * Adds a new open event.
     * @param role caller's role
     * @param event event details
     * @return stored event
     */
    public synchronized Event createEvent(Role role, Event event) {
        requireOrganizer(role);
        if (event.status() != EventStatus.OPEN) {
            throw new RegistrationException("A new event must be open.");
        }
        if (events.putIfAbsent(event.id(), event) != null) {
            throw new RegistrationException("Event ID already exists: " + event.id());
        }
        return event;
    }

    /**
     * Finds an event by ID.
     * @param id event ID
     * @return matching event
     */
    public synchronized Event getEvent(String id) {
        Event event = events.get(id);
        if (event == null) {
            throw new RegistrationException("Unknown event: " + id);
        }
        return event;
    }

    /**
     * Updates event details before its scheduled start while preserving its status.
     * @param role caller's role
     * @param id event ID
     * @param name event name
     * @param description event description
     * @param location venue
     * @param startsAt scheduled start
     * @param capacity new maximum attendee count
     * @return updated event
     */
    public synchronized Event updateEvent(Role role, String id, String name, String description,
                                          String location, Instant startsAt, int capacity) {
        requireOrganizer(role);
        Event event = getEvent(id);
        if (!clock.instant().isBefore(event.startsAt())) {
            throw new RegistrationException("Event details can only be changed before the event.");
        }
        if (capacity < attendeesForEvent(id).size()) {
            throw new RegistrationException("Capacity cannot be less than active registrations.");
        }
        Event updated = new Event(id, name, description, location, startsAt, capacity, event.status());
        events.put(id, updated);
        return updated;
    }

    /**
     * Closes an open event to further registrations.
     * @param role caller's role
     * @param id event ID
     * @return closed event
     */
    public synchronized Event closeEvent(Role role, String id) {
        requireOrganizer(role);
        Event event = getEvent(id);
        if (event.status() != EventStatus.OPEN) {
            throw new RegistrationException("Only open events can be closed.");
        }
        return changeStatus(event, EventStatus.CLOSED);
    }

    /**
     * Cancels an event and its active registrations.
     * @param role caller's role
     * @param id event ID
     * @return canceled event
     */
    public synchronized Event cancelEvent(Role role, String id) {
        requireOrganizer(role);
        Event event = changeStatus(getEvent(id), EventStatus.CANCELED);
        registrations.replaceAll((key, registration) ->
                registration.eventId().equals(id) && isActive(registration)
                        ? canceled(registration) : registration);
        return event;
    }

    /**
     * Adds an attendee with a unique ID.
     * @param attendee attendee to store
     * @return stored attendee
     */
    public synchronized Attendee createAttendee(Attendee attendee) {
        if (attendees.putIfAbsent(attendee.id(), attendee) != null) {
            throw new RegistrationException("Attendee ID already exists: " + attendee.id());
        }
        return attendee;
    }

    /**
     * Finds an attendee by ID.
     * @param id attendee ID
     * @return matching attendee
     */
    public synchronized Attendee getAttendee(String id) {
        Attendee attendee = attendees.get(id);
        if (attendee == null) {
            throw new RegistrationException("Unknown attendee: " + id);
        }
        return attendee;
    }

    /**
     * Registers an existing attendee for an open event with available capacity.
     * @param eventId event ID
     * @param attendeeId attendee ID
     * @return new active registration
     */
    public synchronized Registration register(String eventId, String attendeeId) {
        Event event = getEvent(eventId);
        getAttendee(attendeeId);
        if (event.status() != EventStatus.OPEN) {
            throw new RegistrationException("The event is not open for registration.");
        }
        long activeCount = 0;
        for (Registration registration : registrations.values()) {
            if (!registration.eventId().equals(eventId)) {
                continue;
            }
            if (registration.attendeeId().equals(attendeeId)) {
                throw new RegistrationException("Attendee already has a registration for this event.");
            }
            if (isActive(registration)) {
                activeCount++;
            }
        }
        if (activeCount >= event.capacity()) {
            throw new RegistrationException("The event is full.");
        }
        UUID id = UUID.randomUUID();
        Registration registration = new Registration(id, eventId, attendeeId, clock.instant(),
                RegistrationStatus.ACTIVE);
        registrations.put(id, registration);
        return registration;
    }

    /**
     * Cancels a registration and makes its seat available again.
     * @param id registration ID
     * @return canceled registration
     */
    public synchronized Registration cancelRegistration(UUID id) {
        Registration registration = registrations.get(id);
        if (registration == null) {
            throw new RegistrationException("Unknown registration: " + id);
        }
        Registration updated = canceled(registration);
        registrations.put(id, updated);
        return updated;
    }

    /**
     * Lists the attendees with active registrations for an event.
     * @param id event ID
     * @return immutable list of registered attendees
     */
    public synchronized List<Attendee> attendeesForEvent(String id) {
        getEvent(id);
        return registrations.values().stream()
                .filter(registration -> registration.eventId().equals(id) && isActive(registration))
                .map(registration -> attendees.get(registration.attendeeId()))
                .toList();
    }

    /**
     * Lists the events for which an attendee has active registrations.
     * @param id attendee ID
     * @return immutable list of registered events
     */
    public synchronized List<Event> eventsForAttendee(String id) {
        getAttendee(id);
        return registrations.values().stream()
                .filter(registration -> registration.attendeeId().equals(id) && isActive(registration))
                .map(registration -> events.get(registration.eventId()))
                .toList();
    }

    /**
     * Replaces a stored event with a copy bearing the new status.
     * @param event original event
     * @param status target status
     * @return updated event
     */
    private Event changeStatus(Event event, EventStatus status) {
        Event updated = new Event(event.id(), event.name(), event.description(), event.location(),
                event.startsAt(), event.capacity(), status);
        events.put(event.id(), updated);
        return updated;
    }

    /**
     * Creates a canceled version of a registration, preserving its history.
     * @param registration original registration
     * @return canceled registration
     */
    private static Registration canceled(Registration registration) {
        return new Registration(registration.id(), registration.eventId(), registration.attendeeId(),
                registration.registeredAt(), RegistrationStatus.CANCELED);
    }

    /**
     * Checks whether the registration occupies a seat.
     * @param registration registration to check
     * @return whether the registration is active
     */
    private static boolean isActive(Registration registration) {
        return registration.status() == RegistrationStatus.ACTIVE;
    }

    /**
     * Enforces organizer authorization for event management.
     * @param role caller's role
     */
    private static void requireOrganizer(Role role) {
        if (role != Role.ORGANIZER) {
            throw new RegistrationException("An organizer role is required.");
        }
    }
}
