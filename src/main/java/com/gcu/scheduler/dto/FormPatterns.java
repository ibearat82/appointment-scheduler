package com.gcu.scheduler.dto;

/**
 * Validation patterns shared by more than one form, so the registration and
 * profile pages always accept the same input (refactored in Milestone 5).
 */
public final class FormPatterns {

    /**
     * Phone numbers: 7 to 20 characters made of digits, spaces, and the
     * symbols ( ) + - . so formats like (602) 555-0100 and +1 602.555.0100 pass.
     */
    public static final String PHONE = "^[0-9()+\\-. ]{7,20}$";

    /** Message shown when a phone number does not match {@link #PHONE}. */
    public static final String PHONE_MESSAGE = "Enter a valid phone number";

    /** Utility class; not meant to be created. */
    private FormPatterns() {
    }
}
