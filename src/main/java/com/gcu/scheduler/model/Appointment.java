package com.gcu.scheduler.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

/**
 * A booking that links one patient, one visit type, and one time slot.
 * Maps to the {@code appointments} table. The UNIQUE key on slot_id means a
 * time slot can hold at most one appointment (no double booking).
 */
@Entity
@Table(name = "appointments")
public class Appointment {

    /** The database id of the appointment (primary key). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The patient who booked the appointment. */
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User patient;

    /** The kind of visit booked. */
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    private VisitType visitType;

    /** The time slot the appointment holds. */
    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "slot_id", nullable = false, unique = true)
    private TimeSlot timeSlot;

    /** The lifecycle status (booked or completed). */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AppointmentStatus status = AppointmentStatus.BOOKED;

    /** The optional notes from the patient for the office. */
    @Column(length = 255)
    private String notes;

    /** The date and time the appointment was booked. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** The date and time the appointment was last changed. */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Creates an empty appointment; JPA and the booking service fill it in.
     */
    public Appointment() {
        // nothing to set up
    }

    /** Sets timestamps before the first insert. */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    /** Refreshes the update timestamp. */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * Returns the database id of the appointment (primary key).
     *
     * @return the database id of the appointment (primary key)
     */
    public Long getId() { return id; }

    /**
     * Sets the database id of the appointment (primary key).
     *
     * @param id the database id of the appointment (primary key)
     */
    public void setId(Long id) { this.id = id; }

    /**
     * Returns the patient who booked the appointment.
     *
     * @return the patient who booked the appointment
     */
    public User getPatient() { return patient; }

    /**
     * Sets the patient who booked the appointment.
     *
     * @param patient the patient who booked the appointment
     */
    public void setPatient(User patient) { this.patient = patient; }

    /**
     * Returns the kind of visit booked.
     *
     * @return the kind of visit booked
     */
    public VisitType getVisitType() { return visitType; }

    /**
     * Sets the kind of visit booked.
     *
     * @param visitType the kind of visit booked
     */
    public void setVisitType(VisitType visitType) { this.visitType = visitType; }

    /**
     * Returns the time slot the appointment holds.
     *
     * @return the time slot the appointment holds
     */
    public TimeSlot getTimeSlot() { return timeSlot; }

    /**
     * Sets the time slot the appointment holds.
     *
     * @param timeSlot the time slot the appointment holds
     */
    public void setTimeSlot(TimeSlot timeSlot) { this.timeSlot = timeSlot; }

    /**
     * Returns the lifecycle status (booked or completed).
     *
     * @return the lifecycle status (booked or completed)
     */
    public AppointmentStatus getStatus() { return status; }

    /**
     * Sets the lifecycle status (booked or completed).
     *
     * @param status the lifecycle status (booked or completed)
     */
    public void setStatus(AppointmentStatus status) { this.status = status; }

    /**
     * Returns the optional notes from the patient for the office.
     *
     * @return the optional notes from the patient for the office
     */
    public String getNotes() { return notes; }

    /**
     * Sets the optional notes from the patient for the office.
     *
     * @param notes the optional notes from the patient for the office
     */
    public void setNotes(String notes) { this.notes = notes; }

    /**
     * Returns the date and time the appointment was booked.
     *
     * @return the date and time the appointment was booked
     */
    public LocalDateTime getCreatedAt() { return createdAt; }

    /**
     * Sets the date and time the appointment was booked.
     *
     * @param createdAt the date and time the appointment was booked
     */
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    /**
     * Returns the date and time the appointment was last changed.
     *
     * @return the date and time the appointment was last changed
     */
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    /**
     * Sets the date and time the appointment was last changed.
     *
     * @param updatedAt the date and time the appointment was last changed
     */
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
