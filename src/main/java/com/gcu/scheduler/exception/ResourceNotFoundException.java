package com.gcu.scheduler.exception;

/**
 * Thrown when a requested record (appointment, slot, visit type, user) does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {

    /** Serialization version for this exception class. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message naming the record and id.
     *
     * @param resource the kind of record, e.g. "Appointment"
     * @param id       the id that was requested
     */
    public ResourceNotFoundException(String resource, Object id) {
        super(resource + " " + id + " was not found.");
    }
}
