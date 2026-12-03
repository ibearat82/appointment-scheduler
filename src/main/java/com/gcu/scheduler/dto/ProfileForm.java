package com.gcu.scheduler.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Form backing object for the My Profile page (email and password are not editable here).
 */
public class ProfileForm {

    /** The first name. */
    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name must be 50 characters or fewer")
    private String firstName;

    /** The last name. */
    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name must be 50 characters or fewer")
    private String lastName;

    /** The phone number. */
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = FormPatterns.PHONE, message = FormPatterns.PHONE_MESSAGE)
    private String phone;

    /** The date of birth. */
    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateOfBirth;

    /**
     * Creates an empty form that Spring MVC binds the request to.
     */
    public ProfileForm() {
        // nothing to set up
    }

    /**
     * Returns the first name.
     *
     * @return the first name
     */
    public String getFirstName() { return firstName; }

    /**
     * Sets the first name.
     *
     * @param firstName the first name
     */
    public void setFirstName(String firstName) { this.firstName = firstName; }

    /**
     * Returns the last name.
     *
     * @return the last name
     */
    public String getLastName() { return lastName; }

    /**
     * Sets the last name.
     *
     * @param lastName the last name
     */
    public void setLastName(String lastName) { this.lastName = lastName; }

    /**
     * Returns the phone number.
     *
     * @return the phone number
     */
    public String getPhone() { return phone; }

    /**
     * Sets the phone number.
     *
     * @param phone the phone number
     */
    public void setPhone(String phone) { this.phone = phone; }

    /**
     * Returns the date of birth.
     *
     * @return the date of birth
     */
    public LocalDate getDateOfBirth() { return dateOfBirth; }

    /**
     * Sets the date of birth.
     *
     * @param dateOfBirth the date of birth
     */
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
}
