package com.gcu.scheduler.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.gcu.scheduler.dto.SlotGenerationForm;
import com.gcu.scheduler.exception.BookingException;
import com.gcu.scheduler.model.TimeSlot;
import com.gcu.scheduler.repository.AppointmentRepository;
import com.gcu.scheduler.repository.TimeSlotRepository;

/**
 * Unit tests for the slot rules in {@link TimeSlotService} (added in Milestone 5).
 * Repositories are mocked and the clock is fixed at Nov 16, 2026 8:00 AM.
 */
@ExtendWith(MockitoExtension.class)
class TimeSlotServiceTest {

    /** Office time zone used by the fixed test clock. */
    private static final ZoneId ZONE = ZoneId.of("America/Phoenix");
    /** The fixed "now" for every test: Nov 16, 2026 at 8:00 AM. */
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 16, 8, 0);

    /** Mock time slot DAO. */
    @Mock private TimeSlotRepository timeSlotRepository;
    /** Mock appointment DAO. */
    @Mock private AppointmentRepository appointmentRepository;

    /** The service under test, built with the mocks and the fixed clock. */
    private TimeSlotService service;

    /** Creates the test class; JUnit calls this for each test. */
    TimeSlotServiceTest() {
        // fields are set up in setUp()
    }

    /** Builds the service with a fixed clock. */
    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(NOW.atZone(ZONE).toInstant(), ZONE);
        service = new TimeSlotService(timeSlotRepository, appointmentRepository, clock);
    }

    /**
     * Builds a slot generation form.
     *
     * @param date     the day
     * @param from     window start
     * @param to       window end
     * @param interval slot length in minutes
     * @return the form
     */
    private SlotGenerationForm form(LocalDate date, LocalTime from, LocalTime to, int interval) {
        SlotGenerationForm f = new SlotGenerationForm();
        f.setDate(date);
        f.setFromTime(from);
        f.setToTime(to);
        f.setIntervalMinutes(interval);
        return f;
    }

    /** A one-hour window with 30-minute slots tomorrow creates two slots. */
    @Test
    void generateSlotsCreatesOneSlotPerInterval() {
        LocalDate tomorrow = NOW.toLocalDate().plusDays(1);

        int created = service.generateSlots(form(tomorrow, LocalTime.of(9, 0), LocalTime.of(10, 0), 30));

        assertEquals(2, created);
        verify(timeSlotRepository, times(2)).save(any(TimeSlot.class));
    }

    /** A slot that already exists is skipped and the others are still created. */
    @Test
    void generateSlotsSkipsExistingSlots() {
        LocalDate tomorrow = NOW.toLocalDate().plusDays(1);
        when(timeSlotRepository.existsBySlotDateAndStartTime(eq(tomorrow), any(LocalTime.class)))
                .thenAnswer(call -> LocalTime.of(9, 0).equals(call.getArgument(1)));

        int created = service.generateSlots(form(tomorrow, LocalTime.of(9, 0), LocalTime.of(10, 0), 30));

        assertEquals(1, created);
        verify(timeSlotRepository, times(1)).save(any(TimeSlot.class));
    }

    /** A window that is entirely in the past creates nothing and reports why. */
    @Test
    void generateSlotsInThePastIsRejected() {
        LocalDate today = NOW.toLocalDate();

        assertThrows(BookingException.class,
                () -> service.generateSlots(form(today, LocalTime.of(6, 0), LocalTime.of(7, 30), 30)));
        verify(timeSlotRepository, never()).save(any(TimeSlot.class));
    }

    /** A slot that holds an appointment cannot be deleted. */
    @Test
    void deleteBookedSlotIsRejected() {
        TimeSlot booked = new TimeSlot();
        booked.setId(5L);
        when(timeSlotRepository.findById(5L)).thenReturn(Optional.of(booked));
        when(appointmentRepository.existsByTimeSlotId(5L)).thenReturn(true);

        assertThrows(BookingException.class, () -> service.deleteSlot(5L));
        verify(timeSlotRepository, never()).delete(any(TimeSlot.class));
    }
}
