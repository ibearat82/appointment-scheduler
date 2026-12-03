package com.gcu.scheduler.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Form backing object for the patient registration page.
 */
public class RegistrationForm {

    /** The first name. */
    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name must be 50 characters or fewer")
    private String firstName;

    /** The last name. */
    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name must be 50 characters or fewer")
    private String lastName;

    /** The email address, also used as the login name. */
    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 100, message = "Email must be 100 characters or fewer")
    private String email;

    /** The phone number. */
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = FormPatterns.PHONE, message = FormPatterns.PHONE_MESSAGE)
    private String phone;

    /** The date of birth. */
    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateOfBirth;

    /** The password typed by the user (hashed before it is saved). */
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 64, message = "Password must be 8 to 64 characters")
    private String password;

    /** The password typed a second time to confirm it. */
    @NotBlank(message = "Please confirm the password")
    private String confirmPassword;

    /**
     * Creates an empty form that Spring MVC binds the request to.
     */
    public RegistrationForm() {
        // nothing to set up
    }

    /**
     * Cross-field check run by Bean Validation: the two password fields must match.
     *
     * @return true when both password fields match
     */
    @AssertTrue(message = "Passwords do not match")
    public boolean isPasswordConfirmed() {
        return password != null && password.equals(confirmPassword);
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
     * Returns the email address, also used as the login name.
     *
     * @return the email address, also used as the login name
     */
    public String getEmail() { return email; }

    /**
     * Sets the email address, also used as the login name.
     *
     * @param email the email address, also used as the login name
     */
    public void setEmail(String email) { this.email = email; }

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

    /**
     * Returns the password typed by the user (hashed before it is saved).
     *
     * @return the password typed by the user (hashed before it is saved)
     */
    public String getPassword() { return password; }

    /**
     * Sets the password typed by the user (hashed before it is saved).
     *
     * @param password the password typed by the user (hashed before it is saved)
     */
    public void setPassword(String password) { this.password = password; }

    /**
     * Returns the password typed a second time to confirm it.
     *
     * @return the password typed a second time to confirm it
     */
    public String getConfirmPassword() { return confirmPassword; }

    /**
     * Sets the password typed a second time to confirm it.
     *
     * @param confirmPassword the password typed a second time to confirm it
     */
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
