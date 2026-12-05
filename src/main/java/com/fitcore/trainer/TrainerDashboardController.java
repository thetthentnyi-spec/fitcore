
package com.fitcore.trainer;

import com.fitcore.attendance.Attendance;
import com.fitcore.attendance.AttendanceRepository;
import com.fitcore.attendance.AttendanceService;
import com.fitcore.attendance.AttendanceStatus;
import com.fitcore.booking.Booking;
import com.fitcore.booking.BookingRepository;
import com.fitcore.gymclass.GymClass;
import com.fitcore.gymclass.GymClassRepository;
import com.fitcore.user.UserAccount;
import com.fitcore.user.UserAccountRepository;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

@Controller
public class TrainerDashboardController {

    private final UserAccountRepository userAccountRepository;
    private final GymClassRepository gymClassRepository;
    private final BookingRepository bookingRepository;
    private final AttendanceRepository attendanceRepository;
    private final AttendanceService attendanceService;

    private static final ZoneId GYM_TIME_ZONE =
            ZoneId.of("Europe/Dublin");

    public TrainerDashboardController(
            UserAccountRepository userAccountRepository,
            GymClassRepository gymClassRepository,
            BookingRepository bookingRepository,
            AttendanceRepository attendanceRepository,
            AttendanceService attendanceService) {

        this.userAccountRepository = userAccountRepository;
        this.gymClassRepository = gymClassRepository;
        this.bookingRepository = bookingRepository;
        this.attendanceRepository = attendanceRepository;
        this.attendanceService = attendanceService;
    }

    // GET CURRENT DATE IN IRELAND
    private LocalDate getToday() {

        return LocalDate.now(GYM_TIME_ZONE);
    }

    // IDENTIFY AND VERIFY LOGGED-IN TRAINER
    private UserAccount getAuthenticatedTrainer(
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Authentication required"
            );
        }

        UserAccount account = userAccountRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "User account not found"
                        ));

        if (!account.isEnabled()
                || !"TRAINER".equals(account.getRole())
                || account.getTrainer() == null) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Invalid trainer account"
            );
        }

        return account;
    }

    // VERIFY CLASS OWNERSHIP
    private GymClass getOwnedClass(
            Long classId,
            Trainer trainer) {

        GymClass gymClass = gymClassRepository
                .findById(classId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Gym class not found"
                        ));

        if (gymClass.getAssignedTrainer() == null
                || !Objects.equals(
                gymClass.getAssignedTrainer().getId(),
                trainer.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorised to access this class"
            );
        }

        return gymClass;
    }

    // GET SCHEDULED CLASS DAY
    private DayOfWeek getScheduledDay(GymClass gymClass) {

        try {

            return DayOfWeek.valueOf(
                    gymClass.getDayOfWeek()
                            .trim()
                            .toUpperCase(Locale.ROOT)
            );

        } catch (IllegalArgumentException |
                 NullPointerException exception) {

            return null;
        }
    }

    // DEFAULT TO TODAY OR NEXT SCHEDULED SESSION
    private LocalDate getDefaultSessionDate(
            GymClass gymClass) {

        DayOfWeek scheduledDay =
                getScheduledDay(gymClass);

        if (scheduledDay == null) {
            return getToday();
        }

        return getToday().with(
                TemporalAdjusters.nextOrSame(
                        scheduledDay
                )
        );
    }

    // VALIDATE SESSION DATE FOR VIEWING PARTICIPANTS
    private String validateSessionDate(
            GymClass gymClass,
            LocalDate sessionDate) {

        if (sessionDate == null) {

            return "Please select a session date.";
        }

        DayOfWeek scheduledDay =
                getScheduledDay(gymClass);

        if (scheduledDay == null) {

            return "This class has an invalid schedule. "
                    + "Please contact the administrator.";
        }

        if (sessionDate.getDayOfWeek() != scheduledDay) {

            return "This class is scheduled for "
                    + gymClass.getDayOfWeek()
                    + " only. Please select a valid session date.";
        }

        return null;
    }

    // VALIDATE SESSION DATE FOR RECORDING ATTENDANCE
    private String validateAttendanceDate(
            GymClass gymClass,
            LocalDate sessionDate) {

        String sessionError =
                validateSessionDate(gymClass, sessionDate);

        if (sessionError != null) {
            return sessionError;
        }

        if (sessionDate.isAfter(getToday())) {

            return "Attendance cannot be recorded "
                    + "for future sessions.";
        }

        return null;
    }

    // DISPLAY TRAINER DASHBOARD
    @GetMapping("/trainer/dashboard")
    public String showTrainerDashboard(
            Authentication authentication,
            Model model) {

        UserAccount account =
                getAuthenticatedTrainer(authentication);

        Trainer trainer = account.getTrainer();

        List<GymClass> assignedClasses =
                gymClassRepository.findByAssignedTrainer_Id(
                        trainer.getId()
                );

        model.addAttribute("trainer", trainer);
        model.addAttribute("username", account.getUsername());
        model.addAttribute("assignedClasses", assignedClasses);

        model.addAttribute(
                "totalAssignedClasses",
                assignedClasses.size()
        );

        return "trainer-dashboard";
    }

    // DISPLAY CLASS PARTICIPANTS AND ATTENDANCE
    @GetMapping("/trainer/classes/{classId}/participants")
    public String viewClassParticipants(
            @PathVariable Long classId,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate sessionDate,

            Authentication authentication,
            Model model) {

        UserAccount account =
                getAuthenticatedTrainer(authentication);

        Trainer trainer = account.getTrainer();

        GymClass gymClass =
                getOwnedClass(classId, trainer);

        // DEFAULT TO NEXT SCHEDULED SESSION
        if (sessionDate == null) {

            sessionDate = getDefaultSessionDate(gymClass);
        }

        // VALIDATE SELECTED SESSION
        String sessionError =
                validateSessionDate(gymClass, sessionDate);

        boolean validSessionDate =
                sessionError == null;

        // CHECK WHETHER THIS IS A FUTURE SESSION
        boolean futureSession =
                sessionDate.isAfter(getToday());

        // CHECK WHETHER ATTENDANCE CAN BE RECORDED
        boolean canMarkAttendance =
                validSessionDate && !futureSession;

        // RETRIEVE RESERVATIONS FOR SELECTED SESSION ONLY
        List<Booking> participants = validSessionDate
                ? bookingRepository
                .findByGymClass_IdAndSessionDate(
                        classId,
                        sessionDate
                )
                : List.of();

        int totalParticipants = participants.size();

        int remainingCapacity = Math.max(
                0,
                gymClass.getCapacity() - totalParticipants
        );

        // PREPARE ATTENDANCE MAP
        Map<Long, AttendanceStatus> attendanceMap =
                new HashMap<>();

        for (Booking booking : participants) {

            attendanceMap.put(
                    booking.getId(),
                    AttendanceStatus.PENDING
            );
        }

        // LOAD ATTENDANCE FOR SELECTED SESSION
        if (canMarkAttendance) {

            List<Attendance> attendanceRecords =
                    attendanceRepository
                            .findByBooking_GymClass_IdAndSessionDate(
                                    classId,
                                    sessionDate
                            );

            for (Attendance attendance : attendanceRecords) {

                Long bookingId =
                        attendance.getBooking().getId();

                if (attendanceMap.containsKey(bookingId)) {

                    attendanceMap.put(
                            bookingId,
                            attendance.getStatus()
                    );
                }
            }
        }

        // CALCULATE ATTENDANCE STATISTICS
        long totalPresent = attendanceMap.values()
                .stream()
                .filter(status ->
                        status == AttendanceStatus.PRESENT)
                .count();

        long totalAbsent = attendanceMap.values()
                .stream()
                .filter(status ->
                        status == AttendanceStatus.ABSENT)
                .count();

        long totalPending =
                totalParticipants - totalPresent - totalAbsent;

        // SEND CLASS INFORMATION
        model.addAttribute("trainer", trainer);
        model.addAttribute("username", account.getUsername());
        model.addAttribute("gymClass", gymClass);
        model.addAttribute("participants", participants);
        model.addAttribute("totalParticipants", totalParticipants);
        model.addAttribute("remainingCapacity", remainingCapacity);

        // SEND ATTENDANCE INFORMATION
        model.addAttribute("sessionDate", sessionDate);
        model.addAttribute("today", getToday());
        model.addAttribute("attendanceMap", attendanceMap);
        model.addAttribute("totalPresent", totalPresent);
        model.addAttribute("totalAbsent", totalAbsent);
        model.addAttribute("totalPending", totalPending);

        // SEND SESSION VALIDATION INFORMATION
        model.addAttribute("validSessionDate", validSessionDate);
        model.addAttribute("sessionError", sessionError);
        model.addAttribute("futureSession", futureSession);
        model.addAttribute("canMarkAttendance", canMarkAttendance);

        return "trainer-participants";
    }

    // RECORD OR UPDATE MEMBER ATTENDANCE
    @PostMapping("/trainer/classes/{classId}/attendance")
    public String markAttendance(
            @PathVariable Long classId,

            @RequestParam Long bookingId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate sessionDate,

            @RequestParam AttendanceStatus status,

            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        // VERIFY TRAINER ACCOUNT
        UserAccount account =
                getAuthenticatedTrainer(authentication);

        // VERIFY CLASS OWNERSHIP
        GymClass gymClass =
                getOwnedClass(classId, account.getTrainer());

        // VERIFY BOOKING EXISTS
        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Booking not found"
                        ));

        // VERIFY BOOKING BELONGS TO REQUESTED CLASS
        if (!Objects.equals(
                booking.getGymClass().getId(),
                gymClass.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This booking does not belong to this class"
            );
        }

        // PRESERVE SELECTED SESSION DATE
        redirectAttributes.addAttribute(
                "sessionDate",
                sessionDate.toString()
        );

        String redirectUrl =
                "redirect:/trainer/classes/"
                        + classId
                        + "/participants";

        // VALIDATE ATTENDANCE SESSION DATE
        String sessionError =
                validateAttendanceDate(gymClass, sessionDate);

        if (sessionError != null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    sessionError
            );

            return redirectUrl;
        }

        // VERIFY EXACT RESERVED SESSION DATE
        if (!Objects.equals(
                booking.getSessionDate(),
                sessionDate)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "This member does not have a reservation "
                            + "for the selected session date."
            );

            return redirectUrl;
        }

        // VALIDATE ATTENDANCE STATUS
        if (status != AttendanceStatus.PRESENT
                && status != AttendanceStatus.ABSENT) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please select Present or Absent."
            );

            return redirectUrl;
        }

        try {

            // SAVE ATTENDANCE USING SERVICE
            attendanceService.markAttendance(
                    bookingId,
                    sessionDate,
                    status,
                    account.getUsername()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Attendance updated successfully!"
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return redirectUrl;
    }
}
