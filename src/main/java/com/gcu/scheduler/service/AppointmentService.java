package com.gcu.scheduler.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gcu.scheduler.dto.BookingForm;
import com.gcu.scheduler.exception.AccessDeniedBusinessException;
import com.gcu.scheduler.exception.BookingException;
import com.gcu.scheduler.exception.ResourceNotFoundException;
import com.gcu.scheduler.model.Appointment;
import com.gcu.scheduler.model.AppointmentStatus;
import com.gcu.scheduler.model.Role;
import com.gcu.scheduler.model.TimeSlot;
import com.gcu.scheduler.model.User;
import com.gcu.scheduler.model.VisitType;
import com.gcu.scheduler.repository.AppointmentRepository;
import com.gcu.scheduler.repository.TimeSlotRepository;

/**
 * Business service holding the booking rules: no double booking, no past
 * dates, only active visit types, and patients may change only their own appointments.
 */
@Service
public class AppointmentService {

    /** Logger for business events that are not plain method entry/exit. */
    private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);

    /** Message shown when a slot is taken by someone else (checked in two places). */
    static final String SLOT_TAKEN_MESSAGE = "Sorry, that time slot was just taken. Please choose another time.";

    /** Appointment DAO. */
    private final AppointmentRepository appointmentRepository;
    /** Time slot DAO (used to lock, close, and reopen slots). */
    private final TimeSlotRepository timeSlotRepository;
    /** Looks up visit types. */
    private final VisitTypeService visitTypeService;
    /** Looks up the logged-in user. */
    private final UserService userService;
    /** Clock in the office time zone; replaced by a fixed clock in unit tests. */
    private final Clock clock;

    /**
     * Creates the service with its collaborators (constructor injection).
     *
     * @param appointmentRepository appointment DAO (injected)
     * @param timeSlotRepository    time slot DAO (injected)
     * @param visitTypeService      visit type service (injected)
     * @param userService           user service (injected)
     * @param clock                 clock in the office time zone (injected)
     */
    public AppointmentService(AppointmentRepository appointmentRepository, TimeSlotRepository timeSlotRepository,
                              VisitTypeService visitTypeService, UserService userService, Clock clock) {
        this.appointmentRepository = appointmentRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.visitTypeService = visitTypeService;
        this.userService = userService;
        this.clock = clock;
    }

    /**
     * Books an appointment for the logged-in patient.
     *
     * @param patientEmail the logged-in patient's email
     * @param form         validated booking form
     * @return the saved appointment
     * @throws BookingException if the slot is taken, in the past, or the visit type is inactive
     */
    @Transactional
    public Appointment book(String patientEmail, BookingForm form) {
        User patient = userService.findByEmail(patientEmail);
        VisitType visitType = requireActiveVisitType(form.getVisitTypeId());
        TimeSlot slot = lockOpenFutureSlot(form.getSlotId());

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setVisitType(visitType);
        appointment.setTimeSlot(slot);
        appointment.setStatus(AppointmentStatus.BOOKED);
        appointment.setNotes(cleanNotes(form.getNotes()));

        slot.setAvailable(false);
        Appointment saved = saveCatchingDoubleBooking(appointment);
        timeSlotRepository.save(slot);
        return saved;
    }

    /**
     * Moves an appointment to a new slot and/or visit type. The old slot is
     * released only after the new slot is confirmed free.
     *
     * @param appointmentId the appointment to change
     * @param userEmail     the logged-in user's email
     * @param form          validated booking form with the new choices
     * @return the updated appointment
     * @throws BookingException if the appointment is completed or past, the
     *         visit type is inactive, or the new slot is taken or past
     */
    @Transactional
    public Appointment reschedule(Long appointmentId, String userEmail, BookingForm form) {
        Appointment appointment = findForUser(appointmentId, userEmail);
        requireChangeable(appointment);

        VisitType visitType = requireActiveVisitType(form.getVisitTypeId());
        appointment.setVisitType(visitType);
        appointment.setNotes(cleanNotes(form.getNotes()));

        TimeSlot oldSlot = appointment.getTimeSlot();
        if (!oldSlot.getId().equals(form.getSlotId())) {
            TimeSlot newSlot = lockOpenFutureSlot(form.getSlotId());
            newSlot.setAvailable(false);
            appointment.setTimeSlot(newSlot);
            oldSlot.setAvailable(true);
            timeSlotRepository.save(newSlot);
            timeSlotRepository.save(oldSlot);
        }
        return saveCatchingDoubleBooking(appointment);
    }

    /**
     * Cancels an appointment: the row is deleted and its slot reopened.
     *
     * @param appointmentId the appointment to cancel
     * @param userEmail     the logged-in user's email
     * @throws BookingException if the appointment is completed or in the past
     */
    @Transactional
    public void cancel(Long appointmentId, String userEmail) {
        Appointment appointment = findForUser(appointmentId, userEmail);
        requireChangeable(appointment);
        TimeSlot slot = appointment.getTimeSlot();
        appointmentRepository.delete(appointment);
        appointmentRepository.flush();
        slot.setAvailable(true);
        timeSlotRepository.save(slot);
    }

    /**
     * Marks a past or current appointment as completed (admin only).
     *
     * @param appointmentId the appointment id
     * @throws ResourceNotFoundException if the appointment does not exist
     */
    @Transactional
    public void markCompleted(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", appointmentId));
        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);
        log.info("Appointment {} marked completed", appointmentId);
    }

    /**
     * Loads an appointment, checking that the user owns it or is an admin.
     *
     * @param appointmentId the appointment id
     * @param userEmail     the logged-in user's email
     * @return the appointment
     * @throws AccessDeniedBusinessException if a patient asks for someone else's appointment
     */
    @Transactional(readOnly = true)
    public Appointment findForUser(Long appointmentId, String userEmail) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", appointmentId));
        User user = userService.findByEmail(userEmail);
        boolean owner = appointment.getPatient().getId().equals(user.getId());
        if (!owner && user.getRole() != Role.ADMIN) {
            log.warn("User {} tried to access appointment {} owned by someone else", userEmail, appointmentId);
            throw new AccessDeniedBusinessException("You can only view or change your own appointments.");
        }
        return appointment;
    }

    /**
     * Lists every appointment of one patient, past and upcoming.
     *
     * @param patientEmail the logged-in patient's email
     * @return the patient's appointments in date/time order
     */
    @Transactional(readOnly = true)
    public List<Appointment> findForPatient(String patientEmail) {
        User patient = userService.findByEmail(patientEmail);
        return appointmentRepository.findByPatientIdOrdered(patient.getId());
    }

    /**
     * Lists the patient's appointments that are still booked and have not started.
     *
     * @param patientEmail the logged-in patient's email
     * @return the patient's upcoming booked appointments
     */
    @Transactional(readOnly = true)
    public List<Appointment> findUpcomingForPatient(String patientEmail) {
        LocalDateTime now = LocalDateTime.now(clock);
        return findForPatient(patientEmail).stream()
                .filter(a -> a.getStatus() == AppointmentStatus.BOOKED && !a.getTimeSlot().isInPast(now))
                .toList();
    }

    /**
     * Lists every appointment in the system (office staff view).
     *
     * @return all appointments in date/time order
     */
    @Transactional(readOnly = true)
    public List<Appointment> findAll() {
        return appointmentRepository.findAllOrdered();
    }

    /**
     * Lists one day's appointments for the office schedule.
     *
     * @param date the day
     * @return appointments on that day in time order
     */
    @Transactional(readOnly = true)
    public List<Appointment> findByDate(LocalDate date) {
        return appointmentRepository.findByDate(date);
    }

    /**
     * Gives today's date from the injected clock so pages and tests agree.
     *
     * @return today's date in the office time zone
     */
    public LocalDate today() {
        return LocalDate.now(clock);
    }

    // ---------------------------------------------------------------- helpers

    /**
     * Loads a visit type and checks that patients may still book it.
     *
     * @param visitTypeId the visit type id from the form
     * @return the active visit type
     * @throws BookingException if the visit type has been deactivated
     */
    private VisitType requireActiveVisitType(Long visitTypeId) {
        VisitType visitType = visitTypeService.findById(visitTypeId);
        if (!visitType.isActive()) {
            throw new BookingException("That visit type is no longer offered. Please choose another.");
        }
        return visitType;
    }

    /**
     * Locks a slot row and checks it can be booked: it must exist, be in the
     * future, and have no appointment.
     *
     * @param slotId the slot id from the form
     * @return the locked, open slot
     * @throws ResourceNotFoundException if the slot does not exist
     * @throws BookingException if the slot is in the past or already taken
     */
    private TimeSlot lockOpenFutureSlot(Long slotId) {
        TimeSlot slot = timeSlotRepository.findByIdForUpdate(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Time slot", slotId));
        if (slot.isInPast(LocalDateTime.now(clock))) {
            throw new BookingException("That time has already passed. Please choose a future time.");
        }
        if (!slot.isAvailable() || appointmentRepository.existsByTimeSlotId(slotId)) {
            throw new BookingException(SLOT_TAKEN_MESSAGE);
        }
        return slot;
    }

    /**
     * Checks that an appointment may still be rescheduled or cancelled.
     *
     * @param appointment the appointment to change
     * @throws BookingException if it is completed or already in the past
     */
    private void requireChangeable(Appointment appointment) {
        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new BookingException("Completed appointments cannot be changed.");
        }
        if (appointment.getTimeSlot().isInPast(LocalDateTime.now(clock))) {
            throw new BookingException("Past appointments cannot be changed.");
        }
    }

    /**
     * Saves and flushes an appointment so the database's UNIQUE key on
     * slot_id is checked now, turning a race into a friendly message.
     *
     * @param appointment the appointment to save
     * @return the saved appointment
     * @throws BookingException if another booking took the slot first
     */
    private Appointment saveCatchingDoubleBooking(Appointment appointment) {
        try {
            return appointmentRepository.saveAndFlush(appointment);
        } catch (DataIntegrityViolationException e) {
            // UNIQUE key on appointments.slot_id caught a race the service check missed
            log.warn("Double booking blocked by database constraint: {}", e.getMostSpecificCause().getMessage());
            throw new BookingException(SLOT_TAKEN_MESSAGE);
        }
    }

    /**
     * Trims patient notes and stores blank notes as null.
     *
     * @param notes notes typed on the form (may be null)
     * @return trimmed notes, or null if empty
     */
    private String cleanNotes(String notes) {
        return (notes == null || notes.isBlank()) ? null : notes.trim();
    }
}
