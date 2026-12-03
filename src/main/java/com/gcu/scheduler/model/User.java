package com.gcu.scheduler.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * A person who can log in: either a patient or office staff (admin).
 * Maps to the {@code users} table.
 */
@Entity
@Table(name = "users")
public class User {

    /** The database id of the user (primary key). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The first name. */
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    /** The last name. */
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    /** The email address, also used as the login name. */
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    /** The phone number. */
    @Column(length = 20)
    private String phone;

    /** The date of birth. */
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    /** The BCrypt hash of the password (the plain password is never stored). */
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    /** The security role (patient or office staff). */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.PATIENT;

    /** The date and time the account was created. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Creates an empty user; JPA and the user service fill it in.
     */
    public User() {
        // nothing to set up
    }

    /** Sets the creation timestamp before the first insert. */
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    /**
     * Joins the first and last name for display.
     *
     * @return the user's full name, first then last
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Returns the database id of the user (primary key).
     *
     * @return the database id of the user (primary key)
     */
    public Long getId() { return id; }

    /**
     * Sets the database id of the user (primary key).
     *
     * @param id the database id of the user (primary key)
     */
    public void setId(Long id) { this.id = id; }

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
     * Returns the BCrypt hash of the password (the plain password is never stored).
     *
     * @return the BCrypt hash of the password (the plain password is never stored)
     */
    public String getPasswordHash() { return passwordHash; }

    /**
     * Sets the BCrypt hash of the password (the plain password is never stored).
     *
     * @param passwordHash the BCrypt hash of the password (the plain password is never stored)
     */
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    /**
     * Returns the security role (patient or office staff).
     *
     * @return the security role (patient or office staff)
     */
    public Role getRole() { return role; }

    /**
     * Sets the security role (patient or office staff).
     *
     * @param role the security role (patient or office staff)
     */
    public void setRole(Role role) { this.role = role; }

    /**
     * Returns the date and time the account was created.
     *
     * @return the date and time the account was created
     */
    public LocalDateTime getCreatedAt() { return createdAt; }

    /**
     * Sets the date and time the account was created.
     *
     * @param createdAt the date and time the account was created
     */
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
