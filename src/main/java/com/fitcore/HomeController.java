package com.fitcore;

import com.fitcore.member.MemberRepository;
import com.fitcore.gymclass.GymClassRepository;
import com.fitcore.booking.BookingRepository;
import com.fitcore.trainer.TrainerRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final MemberRepository memberRepository;
    private final GymClassRepository gymClassRepository;
    private final BookingRepository bookingRepository;
    private final TrainerRepository trainerRepository;

    public HomeController(
            MemberRepository memberRepository,
            GymClassRepository gymClassRepository,
            BookingRepository bookingRepository,
            TrainerRepository trainerRepository) {

        this.memberRepository = memberRepository;
        this.gymClassRepository = gymClassRepository;
        this.bookingRepository = bookingRepository;
        this.trainerRepository = trainerRepository;
    }

    @GetMapping("/")
    public String home(Model model) {

        // Count registered members
        long totalMembers = memberRepository.count();

        // Count registered trainers
        long totalTrainers = trainerRepository.count();

        // Count gym classes
        long totalClasses = gymClassRepository.count();

        // Count existing reservations
        long totalBookings = bookingRepository.count();

        // Send statistics to Thymeleaf
        model.addAttribute("totalMembers", totalMembers);
        model.addAttribute("totalTrainers", totalTrainers);
        model.addAttribute("totalClasses", totalClasses);
        model.addAttribute("totalBookings", totalBookings);

        return "index";
    }
}