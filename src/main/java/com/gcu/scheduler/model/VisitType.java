package com.gcu.scheduler.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * A kind of visit a patient can book (annual checkup, sick visit, follow-up...).
 * Maps to the {@code services} table from the ER diagram. The class is named
 * VisitType rather than Service to avoid clashing with Spring's @Service annotation.
 */
@Entity
@Table(name = "services")
public class VisitType {

    /** The database id of the visit type (primary key). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The name shown to patients, unique across visit types. */
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be 100 characters or fewer")
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    /** The short description shown to patients. */
    @Size(max = 255, message = "Description must be 255 characters or fewer")
    @Column(length = 255)
    private String description;

    /** The length of the visit in minutes (10 to 240). */
    @Min(value = 10, message = "Duration must be at least 10 minutes")
    @Max(value = 240, message = "Duration must be 240 minutes or fewer")
    @Column(name = "duration_minutes", nullable = false)
    private int durationMinutes = 30;

    /** Whether patients can still book this visit type. */
    @Column(nullable = false)
    private boolean active = true;

    /**
     * Creates a visit type with the defaults (30 minutes, active), used by the admin form.
     */
    public VisitType() {
        // nothing to set up
    }

    /**
     * Returns the database id of the visit type (primary key).
     *
     * @return the database id of the visit type (primary key)
     */
    public Long getId() { return id; }

    /**
     * Sets the database id of the visit type (primary key).
     *
     * @param id the database id of the visit type (primary key)
     */
    public void setId(Long id) { this.id = id; }

    /**
     * Returns the name shown to patients, unique across visit types.
     *
     * @return the name shown to patients, unique across visit types
     */
    public String getName() { return name; }

    /**
     * Sets the name shown to patients, unique across visit types.
     *
     * @param name the name shown to patients, unique across visit types
     */
    public void setName(String name) { this.name = name; }

    /**
     * Returns the short description shown to patients.
     *
     * @return the short description shown to patients
     */
    public String getDescription() { return description; }

    /**
     * Sets the short description shown to patients.
     *
     * @param description the short description shown to patients
     */
    public void setDescription(String description) { this.description = description; }

    /**
     * Returns the length of the visit in minutes (10 to 240).
     *
     * @return the length of the visit in minutes (10 to 240)
     */
    public int getDurationMinutes() { return durationMinutes; }

    /**
     * Sets the length of the visit in minutes (10 to 240).
     *
     * @param durationMinutes the length of the visit in minutes (10 to 240)
     */
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    /**
     * Returns whether patients can still book this visit type.
     *
     * @return true if patients can still book this visit type
     */
    public boolean isActive() { return active; }

    /**
     * Sets whether patients can still book this visit type.
     *
     * @param active true if patients can still book this visit type
     */
    public void setActive(boolean active) { this.active = active; }
}
