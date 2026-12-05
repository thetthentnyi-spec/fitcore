
package com.fitcore;

import com.fitcore.gymclass.GymClass;
import com.fitcore.gymclass.GymClassRepository;
import com.fitcore.booking.Booking;
import com.fitcore.booking.BookingRepository;
import com.fitcore.trainer.Trainer;
import com.fitcore.trainer.TrainerRepository;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Objects;

@Controller
public class ClassController {

    private final GymClassRepository gymClassRepository;
    private final BookingRepository bookingRepository;
    private final TrainerRepository trainerRepository;

    public ClassController(
            GymClassRepository gymClassRepository,
            BookingRepository bookingRepository,
            TrainerRepository trainerRepository) {

        this.gymClassRepository = gymClassRepository;
        this.bookingRepository = bookingRepository;
        this.trainerRepository = trainerRepository;
    }

    // CALCULATE NEXT UPCOMING SESSION
    private LocalDate getNextSessionDate(GymClass gymClass) {

        DayOfWeek scheduledDay = DayOfWeek.valueOf(
                gymClass.getDayOfWeek().toUpperCase(Locale.ROOT)
        );

        LocalDate today = LocalDate.now();

        LocalDate nextSession = today.with(
                TemporalAdjusters.nextOrSame(scheduledDay)
        );

        // If today's session has already started,
        // display the following week's session
        if (nextSession.equals(today)
                && gymClass.getStartTime() != null
                && !gymClass.getStartTime().isAfter(LocalTime.now())) {

            nextSession = nextSession.plusWeeks(1);
        }

        return nextSession;
    }

    // DISPLAY ALL GYM CLASSES
    @GetMapping("/classes")
    public String showClasses(Model model) {

        List<GymClass> classes = gymClassRepository.findAll(
                Sort.by(Sort.Direction.ASC, "id")
        );

        Map<Long, Long> bookedCounts = new HashMap<>();
        Map<Long, Long> availableSpaces = new HashMap<>();
        Map<Long, LocalDate> nextSessionDates = new HashMap<>();

        for (GymClass gymClass : classes) {

            LocalDate nextSession =
                    getNextSessionDate(gymClass);

            long booked = bookingRepository
                    .countByGymClass_IdAndSessionDate(
                            gymClass.getId(),
                            nextSession
                    );

            long available = Math.max(
                    0,
                    gymClass.getCapacity() - booked
            );

            nextSessionDates.put(
                    gymClass.getId(),
                    nextSession
            );

            bookedCounts.put(gymClass.getId(), booked);

            availableSpaces.put(
                    gymClass.getId(),
                    available
            );
        }

        model.addAttribute("classes", classes);
        model.addAttribute("bookedCounts", bookedCounts);
        model.addAttribute("availableSpaces", availableSpaces);
        model.addAttribute("nextSessionDates", nextSessionDates);

        return "classes";
    }

    // DISPLAY ADD CLASS FORM
    @GetMapping("/classes/new")
    public String showNewClassForm(Model model) {

        model.addAttribute("gymClass", new GymClass());
        model.addAttribute("trainers", trainerRepository.findAll());

        return "class-form";
    }

    // SAVE NEW OR EDITED CLASS
    @PostMapping("/classes/save")
    public String saveClass(
            @ModelAttribute("gymClass") GymClass gymClass,
            BindingResult bindingResult,
            @RequestParam(value = "trainerId", required = false)
            Long trainerId,
            Model model,
            RedirectAttributes redirectAttributes) {

        model.addAttribute("trainers", trainerRepository.findAll());
        model.addAttribute("selectedTrainerId", trainerId);

        GymClass existingClass = null;

        // CHECK WHETHER EXISTING CLASS IS VALID
        if (gymClass.getId() != null) {

            existingClass = gymClassRepository
                    .findById(gymClass.getId())
                    .orElse(null);

            if (existingClass == null) {

                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "Gym class not found."
                );

                return "redirect:/classes";
            }
        }

        // VALIDATE SELECTED TRAINER
        Trainer trainer = null;

        if (trainerId != null) {

            trainer = trainerRepository.findById(trainerId)
                    .orElse(null);
        }

        if (trainer == null) {

            model.addAttribute(
                    "trainerError",
                    "Please select a valid trainer."
            );
        }

        // VALIDATE CLASS NAME
        if (gymClass.getClassName() == null
                || gymClass.getClassName().isBlank()) {

            bindingResult.rejectValue(
                    "className",
                    "required.className",
                    "Class name is required."
            );
        }

        // VALIDATE DAY
        List<String> validDays = List.of(
                "Monday",
                "Tuesday",
                "Wednesday",
                "Thursday",
                "Friday",
                "Saturday",
                "Sunday"
        );

        if (gymClass.getDayOfWeek() == null
                || !validDays.contains(gymClass.getDayOfWeek())) {

            bindingResult.rejectValue(
                    "dayOfWeek",
                    "invalid.dayOfWeek",
                    "Please select a valid day."
            );
        }

        // VALIDATE START TIME
        if (gymClass.getStartTime() == null) {

            bindingResult.rejectValue(
                    "startTime",
                    "required.startTime",
                    "Start time is required."
            );
        }

        // VALIDATE DURATION
        if (gymClass.getDuration() <= 0) {

            bindingResult.rejectValue(
                    "duration",
                    "invalid.duration",
                    "Duration must be greater than zero."
            );
        }

        // VALIDATE CAPACITY
        if (gymClass.getCapacity() <= 0) {

            bindingResult.rejectValue(
                    "capacity",
                    "invalid.capacity",
                    "Capacity must be greater than zero."
            );
        }

        // PROTECT EXISTING RESERVATIONS
        if (existingClass != null) {

            List<Booking> existingBookings =
                    bookingRepository.findByGymClass_Id(
                            gymClass.getId()
                    );

            Map<LocalDate, Long> sessionBookingCounts =
                    new HashMap<>();

            long legacyBookings = 0;

            for (Booking booking : existingBookings) {

                if (booking.getSessionDate() == null) {

                    legacyBookings++;

                } else {

                    sessionBookingCounts.merge(
                            booking.getSessionDate(),
                            1L,
                            Long::sum
                    );
                }
            }

            // FIND THE HIGHEST NUMBER OF BOOKINGS
            // FOR ANY INDIVIDUAL SESSION
            long maximumSessionBookings =
                    sessionBookingCounts.values()
                            .stream()
                            .mapToLong(Long::longValue)
                            .max()
                            .orElse(0L);

            // Temporarily account for undated reservations
            long minimumCapacity =
                    maximumSessionBookings + legacyBookings;

            if (gymClass.getCapacity() < minimumCapacity) {

                bindingResult.rejectValue(
                        "capacity",
                        "capacity.existingBookings",
                        "Capacity cannot be lower than "
                                + minimumCapacity
                                + " because of existing bookings."
                );
            }

            // PREVENT SCHEDULE CHANGES
            // WHILE RESERVATIONS EXIST
            if (!existingBookings.isEmpty()) {

                if (!Objects.equals(
                        existingClass.getDayOfWeek(),
                        gymClass.getDayOfWeek())) {

                    bindingResult.rejectValue(
                            "dayOfWeek",
                            "schedule.existingBookings",
                            "Cannot change the class day while bookings exist."
                    );
                }

                if (!Objects.equals(
                        existingClass.getStartTime(),
                        gymClass.getStartTime())) {

                    bindingResult.rejectValue(
                            "startTime",
                            "schedule.existingBookings",
                            "Cannot change the start time while bookings exist."
                    );
                }
            }
        }

        // RETURN FORM IF VALIDATION FAILS
        if (bindingResult.hasErrors() || trainer == null) {

            return "class-form";
        }

        // ASSIGN REGISTERED TRAINER
        gymClass.setAssignedTrainer(trainer);

        boolean isNewClass = gymClass.getId() == null;

        // SAVE CLASS
        gymClassRepository.save(gymClass);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                isNewClass
                        ? "Gym class created successfully!"
                        : "Gym class updated successfully!"
        );

        return "redirect:/classes";
    }

    // DISPLAY EDIT CLASS FORM
    @GetMapping("/classes/edit/{id}")
    public String showEditClassForm(
            @PathVariable Long id,
            Model model) {

        GymClass gymClass = gymClassRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid class ID: " + id));

        model.addAttribute("gymClass", gymClass);
        model.addAttribute("trainers", trainerRepository.findAll());

        if (gymClass.getAssignedTrainer() != null) {

            model.addAttribute(
                    "selectedTrainerId",
                    gymClass.getAssignedTrainer().getId()
            );
        }

        return "class-form";
    }

    // DELETE CLASS SAFELY
    @PostMapping("/classes/delete/{id}")
    public String deleteClass(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        if (!gymClassRepository.existsById(id)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Gym class not found."
            );

            return "redirect:/classes";
        }

        long bookingCount =
                bookingRepository.countByGymClass_Id(id);

        // PREVENT DELETION IF BOOKINGS EXIST
        if (bookingCount > 0) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Cannot delete this gym class because it has existing bookings. Please cancel the bookings first."
            );

            return "redirect:/classes";
        }

        // DELETE CLASS
        gymClassRepository.deleteById(id);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Gym class deleted successfully!"
        );

        return "redirect:/classes";
    }
}
