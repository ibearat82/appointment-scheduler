package com.gcu.scheduler.exception;

/**
 * Thrown when a business rule blocks a booking action, for example when a
 * slot is already taken or is in the past. The message is safe to show users.
 */
public class BookingException extends RuntimeException {

    /** Serialization version for this exception class. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message that is safe to show the user.
     *
     * @param message a user-friendly description of the rule that was broken
     */
    public BookingException(String message) {
        super(message);
    }
}
