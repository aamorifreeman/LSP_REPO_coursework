package org.howard.edu.lsp.project;

import java.time.Instant;

/**
 * An immutable campus event.
 * @param id event identifier
 * @param name displayed name
 * @param description activity description
 * @param location event venue
 * @param startsAt scheduled start
 * @param capacity maximum number of active registrations
 * @param status registration availability
 */
public record Event(String id, String name, String description, String location,
                    Instant startsAt, int capacity, EventStatus status) {
    /** Validates the event details before construction. */
    public Event {
        if (id == null || id.isBlank() || name == null || name.isBlank()
                || description == null || description.isBlank()
                || location == null || location.isBlank() || startsAt == null
                || capacity < 1 || status == null) {
            throw new RegistrationException("Event requires complete details and positive capacity.");
        }
    }
}
