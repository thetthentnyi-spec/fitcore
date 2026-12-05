
package com.fitcore.booking;

import com.fitcore.member.Member;
import com.fitcore.member.MemberRepository;
import com.fitcore.gymclass.GymClass;
import com.fitcore.gymclass.GymClassRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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

        return "booking-form";
    }

    // SAVE BOOKING WITH VALIDATION
    @PostMapping("/bookings/save")
    public String saveBooking(
            @RequestParam Long memberId,
            @RequestParam Long gymClassId,
            RedirectAttributes redirectAttributes) {

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid member ID"));

        GymClass gymClass = gymClassRepository.findById(gymClassId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid gym class ID"));

        // VALIDATION 1: PREVENT DUPLICATE BOOKINGS
        boolean alreadyBooked =
                bookingRepository.existsByMember_IdAndGymClass_Id(
                        memberId, gymClassId);

        if (alreadyBooked) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "This member has already booked this gym class!"
            );

            return "redirect:/bookings/new";
        }

        // VALIDATION 2: CHECK CLASS CAPACITY
        long currentBookings =
                bookingRepository.countByGymClass_Id(gymClassId);

        int maximumCapacity = gymClass.getCapacity();

        if (currentBookings >= maximumCapacity) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "This gym class is fully booked! No spaces available."
            );

            return "redirect:/bookings/new";
        }

        // CREATE BOOKING
        Booking booking = new Booking();

        booking.setMember(member);
        booking.setGymClass(gymClass);
        booking.setBookingDate(LocalDateTime.now());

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
