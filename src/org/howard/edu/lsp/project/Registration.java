package org.howard.edu.lsp.project;

import java.time.Instant;
import java.util.UUID;

/**
 * A record connecting one attendee to one event.
 * @param id registration identifier
 * @param eventId associated event
 * @param attendeeId associated attendee
 * @param registeredAt registration timestamp
 * @param status registration state
 */
public record Registration(UUID id, String eventId, String attendeeId,
                           Instant registeredAt, RegistrationStatus status) {
}
