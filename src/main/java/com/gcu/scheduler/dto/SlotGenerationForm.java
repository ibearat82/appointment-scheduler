package com.gcu.scheduler.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Form backing object the admin uses to open time slots for a day.
 * Slots of {@code intervalMinutes} are created from {@code fromTime} up to {@code toTime}.
 * For a single slot, set the interval equal to the length of the window.
 */
public class SlotGenerationForm {

    /** The day to open slots on. */
    @NotNull(message = "Date is required")
    @FutureOrPresent(message = "Date cannot be in the past")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;

    /** The time the first slot starts. */
    @NotNull(message = "Start time is required")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime fromTime = LocalTime.of(9, 0);

    /** The time the last slot must end by. */
    @NotNull(message = "End time is required")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime toTime = LocalTime.of(17, 0);

    /** The length of each slot in minutes. */
    @Min(value = 10, message = "Slot length must be at least 10 minutes")
    @Max(value = 240, message = "Slot length must be 240 minutes or fewer")
    private int intervalMinutes = 30;

    /**
     * Creates a form with the default window (9:00 AM to 5:00 PM, 30-minute slots).
     */
    public SlotGenerationForm() {
        // nothing to set up
    }

    /**
     * Cross-field check run by Bean Validation: the window must end after it starts.
     *
     * @return true when the end time is after the start time
     */
    @AssertTrue(message = "End time must be after start time")
    public boolean isTimeRangeValid() {
        return fromTime == null || toTime == null || toTime.isAfter(fromTime);
    }

    /**
     * Returns the day to open slots on.
     *
     * @return the day to open slots on
     */
    public LocalDate getDate() { return date; }

    /**
     * Sets the day to open slots on.
     *
     * @param date the day to open slots on
     */
    public void setDate(LocalDate date) { this.date = date; }

    /**
     * Returns the time the first slot starts.
     *
     * @return the time the first slot starts
     */
    public LocalTime getFromTime() { return fromTime; }

    /**
     * Sets the time the first slot starts.
     *
     * @param fromTime the time the first slot starts
     */
    public void setFromTime(LocalTime fromTime) { this.fromTime = fromTime; }

    /**
     * Returns the time the last slot must end by.
     *
     * @return the time the last slot must end by
     */
    public LocalTime getToTime() { return toTime; }

    /**
     * Sets the time the last slot must end by.
     *
     * @param toTime the time the last slot must end by
     */
    public void setToTime(LocalTime toTime) { this.toTime = toTime; }

    /**
     * Returns the length of each slot in minutes.
     *
     * @return the length of each slot in minutes
     */
    public int getIntervalMinutes() { return intervalMinutes; }

    /**
     * Sets the length of each slot in minutes.
     *
     * @param intervalMinutes the length of each slot in minutes
     */
    public void setIntervalMinutes(int intervalMinutes) { this.intervalMinutes = intervalMinutes; }
}
