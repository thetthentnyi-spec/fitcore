
package com.fitcore;

import com.fitcore.gymclass.GymClass;
import com.fitcore.gymclass.GymClassRepository;
import com.fitcore.booking.BookingRepository;
import com.fitcore.trainer.Trainer;
import com.fitcore.trainer.TrainerRepository;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    // DISPLAY ALL GYM CLASSES
    @GetMapping("/classes")
    public String showClasses(Model model) {

        List<GymClass> classes = gymClassRepository.findAll(
                Sort.by(Sort.Direction.ASC, "id")
        );

        Map<Long, Long> bookedCounts = new HashMap<>();
        Map<Long, Long> availableSpaces = new HashMap<>();

        for (GymClass gymClass : classes) {

            long booked = bookingRepository
                    .countByGymClass_Id(gymClass.getId());

            long available = Math.max(
                    0,
                    gymClass.getCapacity() - booked
            );

            bookedCounts.put(gymClass.getId(), booked);
            availableSpaces.put(gymClass.getId(), available);
        }

        model.addAttribute("classes", classes);
        model.addAttribute("bookedCounts", bookedCounts);
        model.addAttribute("availableSpaces", availableSpaces);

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

        // CHECK WHETHER EXISTING CLASS IS VALID
        if (gymClass.getId() != null
                && !gymClassRepository.existsById(gymClass.getId())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Gym class not found."
            );

            return "redirect:/classes";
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

        // PREVENT CAPACITY BELOW EXISTING BOOKINGS
        if (gymClass.getId() != null) {

            long booked = bookingRepository
                    .countByGymClass_Id(gymClass.getId());

            if (gymClass.getCapacity() < booked) {

                bindingResult.rejectValue(
                        "capacity",
                        "capacity.existingBookings",
                        "Capacity cannot be lower than the number of existing bookings."
                );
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
