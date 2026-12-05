
package com.fitcore.attendance;

import com.fitcore.booking.Booking;
import com.fitcore.booking.BookingRepository;
import com.fitcore.gymclass.GymClass;
import com.fitcore.user.UserAccount;
import com.fitcore.user.UserAccountRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Objects;

@Service
public class AttendanceService {

    private static final Logger logger =
            LoggerFactory.getLogger(AttendanceService.class);

    private final AttendanceRepository attendanceRepository;
    private final BookingRepository bookingRepository;
    private final UserAccountRepository userAccountRepository;

    private static final ZoneId GYM_TIME_ZONE =
            ZoneId.of("Europe/Dublin");

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            BookingRepository bookingRepository,
            UserAccountRepository userAccountRepository) {

        this.attendanceRepository = attendanceRepository;
        this.bookingRepository = bookingRepository;
        this.userAccountRepository = userAccountRepository;
    }

    // RECORD OR UPDATE ATTENDANCE
    @Transactional
    public void markAttendance(
            Long bookingId,
            LocalDate sessionDate,
            AttendanceStatus status,
            String username) {

        logger.debug(
                "Attendance request: bookingId={}, sessionDate={}, status={}",
                bookingId, sessionDate, status
        );

        // IDENTIFY LOGGED-IN TRAINER
        UserAccount account = userAccountRepository
                .findByUsername(username)
                .orElseThrow(() -> {

                    logger.warn(
                            "Attendance denied: user account not found"
                    );

                    return new ResponseStatusException(
                            HttpStatus.FORBIDDEN,
                            "User account not found"
                    );
                });

        // VERIFY TRAINER ACCOUNT
        if (!account.isEnabled()
                || !"TRAINER".equals(account.getRole())
                || account.getTrainer() == null) {

            logger.warn(
                    "Attendance denied: invalid trainer account, accountId={}",
                    account.getId()
            );

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Invalid trainer account"
            );
        }

        // FIND RESERVATION
        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() -> {

                    logger.warn(
                            "Attendance failed: booking not found, bookingId={}",
                            bookingId
                    );

                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Booking not found"
                    );
                });

        GymClass gymClass = booking.getGymClass();

        // VERIFY CLASS OWNERSHIP
        if (gymClass.getAssignedTrainer() == null
                || !Objects.equals(
                gymClass.getAssignedTrainer().getId(),
                account.getTrainer().getId())) {

            logger.warn(
                    "Unauthorised attendance attempt: trainerId={}, classId={}, bookingId={}",
                    account.getTrainer().getId(),
                    gymClass.getId(),
                    bookingId
            );

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot manage attendance for this class"
            );
        }

        // VALIDATE SESSION DATE
        if (sessionDate == null) {

            logger.warn(
                    "Attendance rejected: missing session date, bookingId={}",
                    bookingId
            );

            throw new IllegalArgumentException(
                    "Please select a valid session date."
            );
        }

        // VALIDATE ATTENDANCE STATUS
        if (status != AttendanceStatus.PRESENT
                && status != AttendanceStatus.ABSENT) {

            logger.warn(
                    "Attendance rejected: invalid status, bookingId={}, status={}",
                    bookingId, status
            );

            throw new IllegalArgumentException(
                    "Attendance must be marked as Present or Absent."
            );
        }

        // CHECK WHETHER RESERVATION HAS A SESSION DATE
        if (booking.getSessionDate() == null) {

            logger.warn(
                    "Attendance rejected: reservation has no assigned session date, bookingId={}",
                    bookingId
            );

            throw new IllegalArgumentException(
                    "This reservation does not have an assigned session date. "
                            + "Please contact the administrator."
            );
        }

        // VERIFY EXACT RESERVED SESSION DATE
        if (!sessionDate.equals(booking.getSessionDate())) {

            logger.warn(
                    "Attendance rejected: session date mismatch, bookingId={}, reservedDate={}, requestedDate={}",
                    bookingId,
                    booking.getSessionDate(),
                    sessionDate
            );

            throw new IllegalArgumentException(
                    "This member has a reservation for "
                            + booking.getSessionDate()
                            + " only."
            );
        }

        // GET CURRENT DATE IN IRELAND
        LocalDate today = LocalDate.now(GYM_TIME_ZONE);

        // PREVENT FUTURE ATTENDANCE
        if (sessionDate.isAfter(today)) {

            logger.warn(
                    "Attendance rejected: future session date, bookingId={}, sessionDate={}",
                    bookingId, sessionDate
            );

            throw new IllegalArgumentException(
                    "Cannot record attendance for a future date."
            );
        }

        // VALIDATE CLASS SCHEDULE
        if (!sessionDate.getDayOfWeek().name()
                .equalsIgnoreCase(gymClass.getDayOfWeek())) {

            logger.warn(
                    "Attendance rejected: incorrect session day, classId={}, sessionDate={}",
                    gymClass.getId(), sessionDate
            );

            throw new IllegalArgumentException(
                    "This class is scheduled for "
                            + gymClass.getDayOfWeek()
                            + " only."
            );
        }

        // PREVENT ATTENDANCE BEFORE RESERVATION DATE
        if (booking.getBookingDate() != null
                && sessionDate.isBefore(
                booking.getBookingDate().toLocalDate())) {

            logger.warn(
                    "Attendance rejected: session before reservation date, bookingId={}, sessionDate={}",
                    bookingId, sessionDate
            );

            throw new IllegalArgumentException(
                    "Attendance cannot be recorded before "
                            + "the member's reservation date."
            );
        }

        // FIND EXISTING RECORD OR CREATE A NEW ONE
        Attendance attendance = attendanceRepository
                .findByBooking_IdAndSessionDate(
                        bookingId,
                        sessionDate
                )
                .orElseGet(Attendance::new);

        boolean isNewRecord = attendance.getId() == null;

        AttendanceStatus previousStatus =
                attendance.getStatus();

        // UPDATE ATTENDANCE INFORMATION
        attendance.setBooking(booking);
        attendance.setSessionDate(sessionDate);
        attendance.setStatus(status);

        // SAVE ATTENDANCE
        attendanceRepository.save(attendance);

        // LOG ATTENDANCE OPERATION
        if (isNewRecord) {

            logger.info(
                    "Attendance record prepared: bookingId={}, classId={}, trainerId={}, sessionDate={}, status={}",
                    bookingId,
                    gymClass.getId(),
                    account.getTrainer().getId(),
                    sessionDate,
                    status
            );

        } else {

            logger.info(
                    "Attendance update prepared: bookingId={}, sessionDate={}, previousStatus={}, newStatus={}",
                    bookingId,
                    sessionDate,
                    previousStatus,
                    status
            );
        }
    }
}
