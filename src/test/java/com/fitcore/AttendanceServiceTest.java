
package com.fitcore;

import com.fitcore.attendance.Attendance;
import com.fitcore.attendance.AttendanceRepository;
import com.fitcore.attendance.AttendanceService;
import com.fitcore.attendance.AttendanceStatus;
import com.fitcore.booking.Booking;
import com.fitcore.booking.BookingRepository;
import com.fitcore.gymclass.GymClass;
import com.fitcore.trainer.Trainer;
import com.fitcore.user.UserAccount;
import com.fitcore.user.UserAccountRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AttendanceServiceTest {

    private AttendanceRepository attendanceRepository;
    private BookingRepository bookingRepository;
    private UserAccountRepository userAccountRepository;

    private AttendanceService attendanceService;

    private Booking booking;
    private GymClass gymClass;
    private Trainer trainer;
    private UserAccount account;

    private LocalDate sessionDate;

    @BeforeEach
    void setUp() {

        attendanceRepository = mock(AttendanceRepository.class);
        bookingRepository = mock(BookingRepository.class);
        userAccountRepository = mock(UserAccountRepository.class);

        attendanceService = new AttendanceService(
                attendanceRepository,
                bookingRepository,
                userAccountRepository
        );

        sessionDate = LocalDate.now(
                ZoneId.of("Europe/Dublin")
        ).minusDays(7);

        // CREATE TRAINER
        trainer = new Trainer();

        ReflectionTestUtils.setField(
                trainer, "id", 1L
        );

        // CREATE GYM CLASS
        gymClass = new GymClass();

        ReflectionTestUtils.setField(
                gymClass, "id", 1L
        );

        gymClass.setClassName("Strength Training");
        gymClass.setAssignedTrainer(trainer);
        gymClass.setDayOfWeek(
                sessionDate.getDayOfWeek().name()
        );

        // CREATE BOOKING
        booking = new Booking();

        ReflectionTestUtils.setField(
                booking, "id", 1L
        );

        booking.setGymClass(gymClass);

        booking.setBookingDate(
                sessionDate.minusDays(7).atStartOfDay()
        );

        // ASSIGN RESERVED SESSION DATE
        booking.setSessionDate(sessionDate);

        // CREATE TRAINER ACCOUNT
        account = mock(UserAccount.class);

        when(account.isEnabled()).thenReturn(true);
        when(account.getRole()).thenReturn("TRAINER");
        when(account.getTrainer()).thenReturn(trainer);

        when(userAccountRepository.findByUsername("alex"))
                .thenReturn(Optional.of(account));

        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));
    }

    // TEST 1: VALID ATTENDANCE
    @Test
    void validAttendanceShouldBeSaved() {

        when(attendanceRepository
                .findByBooking_IdAndSessionDate(
                        1L, sessionDate
                ))
                .thenReturn(Optional.empty());

        attendanceService.markAttendance(
                1L,
                sessionDate,
                AttendanceStatus.PRESENT,
                "alex"
        );

        verify(attendanceRepository, times(1))
                .save(argThat(attendance ->
                        attendance.getBooking() == booking
                                && sessionDate.equals(
                                attendance.getSessionDate()
                        )
                                && attendance.getStatus()
                                == AttendanceStatus.PRESENT
                ));
    }

    // TEST 2: FUTURE DATE
    @Test
    void futureAttendanceShouldBeRejected() {

        LocalDate futureDate = LocalDate.now(
                ZoneId.of("Europe/Dublin")
        ).plusDays(7);

        booking.setSessionDate(futureDate);

        gymClass.setDayOfWeek(
                futureDate.getDayOfWeek().name()
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.markAttendance(
                        1L,
                        futureDate,
                        AttendanceStatus.PRESENT,
                        "alex"
                )
        );

        assertEquals(
                "Cannot record attendance for a future date.",
                exception.getMessage()
        );

        verify(attendanceRepository, never())
                .save(any(Attendance.class));
    }

    // TEST 3: INCORRECT CLASS DAY
    @Test
    void wrongClassDayShouldBeRejected() {

        LocalDate wrongDate = sessionDate.minusDays(1);

        booking.setSessionDate(wrongDate);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.markAttendance(
                        1L,
                        wrongDate,
                        AttendanceStatus.PRESENT,
                        "alex"
                )
        );

        assertEquals(
                "This class is scheduled for "
                        + gymClass.getDayOfWeek()
                        + " only.",
                exception.getMessage()
        );

        verify(attendanceRepository, never())
                .save(any(Attendance.class));
    }

    // TEST 4: BEFORE RESERVATION DATE
    @Test
    void attendanceBeforeBookingShouldBeRejected() {

        booking.setBookingDate(
                sessionDate.plusDays(1).atStartOfDay()
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.markAttendance(
                        1L,
                        sessionDate,
                        AttendanceStatus.PRESENT,
                        "alex"
                )
        );

        assertEquals(
                "Attendance cannot be recorded before "
                        + "the member's reservation date.",
                exception.getMessage()
        );

        verify(attendanceRepository, never())
                .save(any(Attendance.class));
    }

    // TEST 5: UNAUTHORISED TRAINER
    @Test
    void unauthorisedTrainerShouldBeRejected() {

        Trainer anotherTrainer = new Trainer();

        ReflectionTestUtils.setField(
                anotherTrainer, "id", 2L
        );

        gymClass.setAssignedTrainer(anotherTrainer);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> attendanceService.markAttendance(
                        1L,
                        sessionDate,
                        AttendanceStatus.PRESENT,
                        "alex"
                )
        );

        assertEquals(
                403,
                exception.getStatusCode().value()
        );

        verify(attendanceRepository, never())
                .save(any(Attendance.class));
    }

    // TEST 6: UPDATE EXISTING ATTENDANCE
    @Test
    void existingAttendanceShouldBeUpdated() {

        Attendance existingAttendance = new Attendance();

        ReflectionTestUtils.setField(
                existingAttendance, "id", 1L
        );

        existingAttendance.setBooking(booking);
        existingAttendance.setSessionDate(sessionDate);
        existingAttendance.setStatus(
                AttendanceStatus.ABSENT
        );

        when(attendanceRepository
                .findByBooking_IdAndSessionDate(
                        1L, sessionDate
                ))
                .thenReturn(Optional.of(existingAttendance));

        attendanceService.markAttendance(
                1L,
                sessionDate,
                AttendanceStatus.PRESENT,
                "alex"
        );

        assertEquals(
                AttendanceStatus.PRESENT,
                existingAttendance.getStatus()
        );

        verify(attendanceRepository, times(1))
                .save(same(existingAttendance));
    }

    // TEST 7: MISSING RESERVED SESSION DATE
    @Test
    void missingReservedSessionDateShouldBeRejected() {

        booking.setSessionDate(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.markAttendance(
                        1L,
                        sessionDate,
                        AttendanceStatus.PRESENT,
                        "alex"
                )
        );

        assertEquals(
                "This reservation does not have an assigned session date. "
                        + "Please contact the administrator.",
                exception.getMessage()
        );

        verify(attendanceRepository, never())
                .save(any(Attendance.class));
    }

    // TEST 8: DIFFERENT RESERVED SESSION DATE
    @Test
    void differentReservedSessionDateShouldBeRejected() {

        LocalDate differentDate = sessionDate.minusDays(7);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.markAttendance(
                        1L,
                        differentDate,
                        AttendanceStatus.PRESENT,
                        "alex"
                )
        );

        assertEquals(
                "This member has a reservation for "
                        + sessionDate
                        + " only.",
                exception.getMessage()
        );

        verify(attendanceRepository, never())
                .save(any(Attendance.class));
    }
}
