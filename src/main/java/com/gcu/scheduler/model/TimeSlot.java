package com.gcu.scheduler.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * One bookable block of the doctor's time on a given day.
 * Maps to the {@code time_slots} table.
 */
@Entity
@Table(name = "time_slots",
       uniqueConstraints = @UniqueConstraint(name = "uk_slot_date_start", columnNames = {"slot_date", "start_time"}))
public class TimeSlot {

    /** The database id of the time slot (primary key). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The day of the slot. */
    @Column(name = "slot_date", nullable = false)
    private LocalDate slotDate;

    /** The time the slot starts. */
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    /** The time the slot ends. */
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    /** Whether the slot is still open for booking. */
    @Column(nullable = false)
    private boolean available = true;

    /**
     * Creates an empty time slot; JPA and the slot service fill it in.
     */
    public TimeSlot() {
        // nothing to set up
    }

    /**
     * Combines the slot's date and start time into one value.
     *
     * @return the date and start time combined
     */
    public LocalDateTime getStartDateTime() {
        return LocalDateTime.of(slotDate, startTime);
    }

    /**
     * Checks whether the slot has already started, so it can no longer be booked or changed.
     *
     * @param now the current date and time
     * @return true if the slot starts before {@code now}
     */
    public boolean isInPast(LocalDateTime now) {
        return getStartDateTime().isBefore(now);
    }

    /**
     * Returns the database id of the time slot (primary key).
     *
     * @return the database id of the time slot (primary key)
     */
    public Long getId() { return id; }

    /**
     * Sets the database id of the time slot (primary key).
     *
     * @param id the database id of the time slot (primary key)
     */
    public void setId(Long id) { this.id = id; }

    /**
     * Returns the day of the slot.
     *
     * @return the day of the slot
     */
    public LocalDate getSlotDate() { return slotDate; }

    /**
     * Sets the day of the slot.
     *
     * @param slotDate the day of the slot
     */
    public void setSlotDate(LocalDate slotDate) { this.slotDate = slotDate; }

    /**
     * Returns the time the slot starts.
     *
     * @return the time the slot starts
     */
    public LocalTime getStartTime() { return startTime; }

    /**
     * Sets the time the slot starts.
     *
     * @param startTime the time the slot starts
     */
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    /**
     * Returns the time the slot ends.
     *
     * @return the time the slot ends
     */
    public LocalTime getEndTime() { return endTime; }

    /**
     * Sets the time the slot ends.
     *
     * @param endTime the time the slot ends
     */
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    /**
     * Returns whether the slot is still open for booking.
     *
     * @return true if the slot is still open for booking
     */
    public boolean isAvailable() { return available; }

    /**
     * Sets whether the slot is still open for booking.
     *
     * @param available true if the slot is still open for booking
     */
    public void setAvailable(boolean available) { this.available = available; }
}
