package org.howard.edu.lsp.project;

/**
 * An immutable attendee record.
 * @param id attendee identifier
 * @param firstName given name
 * @param lastName family name
 * @param email contact address
 */
public record Attendee(String id, String firstName, String lastName, String email) {
    /** Validates the required attendee details. */
    public Attendee {
        if (id == null || id.isBlank() || firstName == null || firstName.isBlank()
                || lastName == null || lastName.isBlank() || email == null || email.isBlank()) {
            throw new RegistrationException("Attendee requires an ID, name, and email.");
        }
    }
}
