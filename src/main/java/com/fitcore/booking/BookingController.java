
package com.fitcore.booking;

import com.fitcore.member.Member;
import com.fitcore.member.MemberRepository;
import com.fitcore.gymclass.GymClass;
import com.fitcore.gymclass.GymClassRepository;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Controller
public class BookingController {

    private final BookingRepository bookingRepository;
    private final MemberRepository memberRepository;
    private final GymClassRepository gymClassRepository;

    public BookingController(
            BookingRepository bookingRepository,
            MemberRepository memberRepository,
            GymClassRepository gymClassRepository) {

        this.bookingRepository = bookingRepository;
        this.memberRepository = memberRepository;
        this.gymClassRepository = gymClassRepository;
    }

    // DISPLAY ALL BOOKINGS
    @GetMapping("/bookings")
    public String showBookings(Model model) {
        model.addAttribute("bookings", bookingRepository.findAll());
        return "bookings";
    }

    // DISPLAY NEW BOOKING FORM
    @GetMapping("/bookings/new")
    public String showNewBookingForm(Model model) {

        model.addAttribute("members", memberRepository.findAll());
        model.addAttribute("classes", gymClassRepository.findAll());
        model.addAttribute("today", LocalDate.now());

        return "booking-form";
    }

    // SAVE BOOKING WITH SESSION DATE VALIDATION
    @PostMapping("/bookings/save")
    public String saveBooking(
            @RequestParam Long memberId,
            @RequestParam Long gymClassId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate sessionDate,
            RedirectAttributes redirectAttributes) {

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid member ID"));

        GymClass gymClass = gymClassRepository.findById(gymClassId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid gym class ID"));

        // VALIDATION 1: SESSION DATE IS REQUIRED
        if (sessionDate == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please select a session date."
            );

            return "redirect:/bookings/new";
        }

        // VALIDATION 2: PREVENT PAST RESERVATIONS
        if (sessionDate.isBefore(LocalDate.now())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "You cannot book a session in the past."
            );

            return "redirect:/bookings/new";
        }

        // VALIDATION 3: CHECK CLASS SCHEDULE
        String selectedDay = sessionDate.getDayOfWeek().name();
        String scheduledDay = String.valueOf(gymClass.getDayOfWeek());

        if (!selectedDay.equalsIgnoreCase(scheduledDay)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "This class only takes place on "
                            + scheduledDay
                            + ". Please select a matching date."
            );

            return "redirect:/bookings/new";
        }

        // VALIDATION 4: PREVENT DUPLICATE SESSION BOOKINGS
        boolean alreadyBooked =
                bookingRepository
                        .existsByMember_IdAndGymClass_IdAndSessionDate(
                                memberId,
                                gymClassId,
                                sessionDate
                        );

        if (alreadyBooked) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "This member has already booked this class for the selected date!"
            );

            return "redirect:/bookings/new";
        }

        // VALIDATION 5: CHECK SESSION CAPACITY
        long currentBookings =
                bookingRepository.countByGymClass_IdAndSessionDate(
                        gymClassId,
                        sessionDate
                );

        int maximumCapacity = gymClass.getCapacity();

        if (currentBookings >= maximumCapacity) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "This session is fully booked! Please select another date."
            );

            return "redirect:/bookings/new";
        }

        // CREATE BOOKING
        Booking booking = new Booking();

        booking.setMember(member);
        booking.setGymClass(gymClass);
        booking.setBookingDate(LocalDateTime.now());
        booking.setSessionDate(sessionDate);

        bookingRepository.save(booking);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Booking created successfully!"
        );

        return "redirect:/bookings";
    }

    // CANCEL BOOKING
    @PostMapping("/bookings/delete/{id}")
    public String deleteBooking(@PathVariable Long id) {

        bookingRepository.deleteById(id);

        return "redirect:/bookings";
    }
}
