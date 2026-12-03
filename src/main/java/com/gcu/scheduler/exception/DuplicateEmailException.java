package com.gcu.scheduler.exception;

/**
 * Thrown when someone registers with an email that already has an account.
 */
public class DuplicateEmailException extends RuntimeException {

    /** Serialization version for this exception class. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message naming the email.
     *
     * @param email the email that is already in use
     */
    public DuplicateEmailException(String email) {
        super("An account with email " + email + " already exists.");
    }
}
