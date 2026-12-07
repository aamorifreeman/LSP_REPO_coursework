package org.howard.edu.lsp.project;

/** Indicates that a registration system operation violates a domain rule. */
public class RegistrationException extends RuntimeException {
    /**
     * Creates an exception with a description of the violated rule.
     * @param message description for the caller
     */
    public RegistrationException(String message) {
        super(message);
    }
}
