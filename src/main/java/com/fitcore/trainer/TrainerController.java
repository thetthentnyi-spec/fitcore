package com.fitcore.trainer;

import com.fitcore.gymclass.GymClassRepository;
import com.fitcore.user.UserAccount;
import com.fitcore.user.UserAccountRepository;

import jakarta.validation.Valid;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Objects;
import java.util.HashSet;
import java.util.Set;

@Controller
public class TrainerController {

    private final TrainerRepository trainerRepository;
    private final GymClassRepository gymClassRepository;
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public TrainerController(
            TrainerRepository trainerRepository,
            GymClassRepository gymClassRepository,
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder) {

        this.trainerRepository = trainerRepository;
        this.gymClassRepository = gymClassRepository;
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // DISPLAY ALL TRAINERS
    @GetMapping("/trainers")
    public String listTrainers(Model model) {

        var trainers = trainerRepository.findAll();

        Set<Long> trainersWithAccounts = new HashSet<>();

        for (Trainer trainer : trainers) {

            if (userAccountRepository.existsByTrainer_Id(
                    trainer.getId())) {

                trainersWithAccounts.add(trainer.getId());
            }
        }

        model.addAttribute("trainers", trainers);

        model.addAttribute(
                "trainersWithAccounts",
                trainersWithAccounts
        );

        return "trainers";
    }

    // DISPLAY ADD TRAINER FORM
    @GetMapping("/trainers/new")
    public String showTrainerForm(Model model) {

        model.addAttribute("trainer", new Trainer());

        return "trainer-form";
    }

    // SAVE TRAINER WITH VALIDATION
    @PostMapping("/trainers/save")
    public String saveTrainer(
            @Valid @ModelAttribute("trainer") Trainer trainer,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "trainer-form";
        }

        String email = trainer.getEmail().trim();

        trainer.setEmail(email);

        trainerRepository.findByEmailIgnoreCase(email)
                .ifPresent(existingTrainer -> {

                    if (!Objects.equals(
                            existingTrainer.getId(),
                            trainer.getId())) {

                        bindingResult.rejectValue(
                                "email",
                                "duplicate.email",
                                "This email address is already registered"
                        );
                    }
                });

        if (bindingResult.hasErrors()) {
            return "trainer-form";
        }

        boolean isNewTrainer = trainer.getId() == null;

        trainerRepository.save(trainer);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                isNewTrainer
                        ? "Trainer registered successfully!"
                        : "Trainer updated successfully!"
        );

        return "redirect:/trainers";
    }

    // DISPLAY EDIT TRAINER FORM
    @GetMapping("/trainers/edit/{id}")
    public String editTrainer(
            @PathVariable Long id,
            Model model) {

        Trainer trainer = trainerRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid trainer ID: " + id
                        ));

        model.addAttribute("trainer", trainer);

        return "trainer-form";
    }

    // DISPLAY TRAINER ACCOUNT CREATION FORM
    @GetMapping("/trainers/account/{id}")
    public String showAccountForm(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Trainer trainer = trainerRepository.findById(id)
                .orElse(null);

        if (trainer == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Trainer not found."
            );

            return "redirect:/trainers";
        }

        if (userAccountRepository.existsByTrainer_Id(id)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "This trainer already has a login account."
            );

            return "redirect:/trainers";
        }

        model.addAttribute("trainer", trainer);

        return "trainer-account-form";
    }

    // CREATE TRAINER LOGIN ACCOUNT
    @PostMapping("/trainers/account/{id}")
    public String createTrainerAccount(
            @PathVariable Long id,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            Model model,
            RedirectAttributes redirectAttributes) {

        Trainer trainer = trainerRepository.findById(id)
                .orElse(null);

        if (trainer == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Trainer not found."
            );

            return "redirect:/trainers";
        }

        if (userAccountRepository.existsByTrainer_Id(id)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "This trainer already has a login account."
            );

            return "redirect:/trainers";
        }

        username = username.trim();

        model.addAttribute("trainer", trainer);
        model.addAttribute("username", username);

        // VALIDATE USERNAME
        if (!username.matches("^[a-zA-Z0-9._-]{3,100}$")) {

            model.addAttribute(
                    "errorMessage",
                    "Username must contain 3 to 100 valid characters."
            );

            return "trainer-account-form";
        }

        // CHECK DUPLICATE USERNAME
        if (userAccountRepository.existsByUsername(username)) {

            model.addAttribute(
                    "errorMessage",
                    "This username is already taken."
            );

            return "trainer-account-form";
        }

        // VALIDATE PASSWORD
        if (password.isBlank()
                || password.length() < 12
                || password.getBytes(
                java.nio.charset.StandardCharsets.UTF_8
        ).length > 72) {

            model.addAttribute(
                    "errorMessage",
                    "Password must contain at least 12 characters "
                            + "and must not exceed 72 UTF-8 bytes."
            );

            return "trainer-account-form";
        }

        // CHECK PASSWORD CONFIRMATION
        if (!password.equals(confirmPassword)) {

            model.addAttribute(
                    "errorMessage",
                    "Passwords do not match."
            );

            return "trainer-account-form";
        }

        // CREATE USER ACCOUNT
        UserAccount account = new UserAccount();

        account.setUsername(username);

        account.setPassword(
                passwordEncoder.encode(password)
        );

        account.setRole("TRAINER");

        account.setEnabled(true);

        account.setTrainer(trainer);

        try {

            userAccountRepository.saveAndFlush(account);

        } catch (DataIntegrityViolationException exception) {

            model.addAttribute(
                    "errorMessage",
                    "Unable to create account. The username "
                            + "or trainer account may already exist."
            );

            return "trainer-account-form";
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Login account created successfully for "
                        + trainer.getFullName() + "!"
        );

        return "redirect:/trainers";
    }

    // DELETE TRAINER SAFELY
    @PostMapping("/trainers/delete/{id}")
    public String deleteTrainer(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        if (!trainerRepository.existsById(id)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Trainer not found."
            );

            return "redirect:/trainers";
        }

        // CHECK ASSIGNED CLASSES
        long assignedClasses =
                gymClassRepository.countByAssignedTrainer_Id(id);

        if (assignedClasses > 0) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Cannot delete this trainer because they have "
                            + assignedClasses
                            + " assigned gym class(es). "
                            + "Please reassign their classes first."
            );

            return "redirect:/trainers";
        }

        // CHECK LINKED USER ACCOUNT
        if (userAccountRepository.existsByTrainer_Id(id)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Cannot delete this trainer because "
                            + "they have a linked login account."
            );

            return "redirect:/trainers";
        }

        // DELETE TRAINER
        try {

            trainerRepository.deleteById(id);

        } catch (DataIntegrityViolationException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Cannot delete this trainer because "
                            + "related records still exist."
            );

            return "redirect:/trainers";
        }

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Trainer deleted successfully!"
        );

        return "redirect:/trainers";
    }
}