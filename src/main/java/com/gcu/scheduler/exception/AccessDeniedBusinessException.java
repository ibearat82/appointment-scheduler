package com.gcu.scheduler.exception;

/**
 * Thrown when a patient tries to view or change an appointment that belongs to someone else.
 */
public class AccessDeniedBusinessException extends RuntimeException {

    /** Serialization version for this exception class. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message that is safe to show the user.
     *
     * @param message description of the denied action
     */
    public AccessDeniedBusinessException(String message) {
        super(message);
    }
}
