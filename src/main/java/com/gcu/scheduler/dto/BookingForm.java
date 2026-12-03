package com.gcu.scheduler.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Form backing object for booking or rescheduling an appointment.
 */
public class BookingForm {

    /** The id of the chosen visit type. */
    @NotNull(message = "Please choose a visit type")
    private Long visitTypeId;

    /** The id of the chosen time slot. */
    @NotNull(message = "Please choose a time slot")
    private Long slotId;

    /** The optional notes from the patient for the office. */
    @Size(max = 255, message = "Notes must be 255 characters or fewer")
    private String notes;

    /**
     * Creates an empty form that Spring MVC binds the request to.
     */
    public BookingForm() {
        // nothing to set up
    }

    /**
     * Returns the id of the chosen visit type.
     *
     * @return the id of the chosen visit type
     */
    public Long getVisitTypeId() { return visitTypeId; }

    /**
     * Sets the id of the chosen visit type.
     *
     * @param visitTypeId the id of the chosen visit type
     */
    public void setVisitTypeId(Long visitTypeId) { this.visitTypeId = visitTypeId; }

    /**
     * Returns the id of the chosen time slot.
     *
     * @return the id of the chosen time slot
     */
    public Long getSlotId() { return slotId; }

    /**
     * Sets the id of the chosen time slot.
     *
     * @param slotId the id of the chosen time slot
     */
    public void setSlotId(Long slotId) { this.slotId = slotId; }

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
}
