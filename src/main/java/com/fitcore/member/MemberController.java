
package com.fitcore.member;

import com.fitcore.booking.BookingRepository;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MemberController {

    private final MemberRepository memberRepository;
    private final BookingRepository bookingRepository;

    public MemberController(
            MemberRepository memberRepository,
            BookingRepository bookingRepository) {

        this.memberRepository = memberRepository;
        this.bookingRepository = bookingRepository;
    }

    // DISPLAY ALL MEMBERS
    @GetMapping("/members")
    public String listMembers(Model model) {

        model.addAttribute("members", memberRepository.findAll());
        return "members";
    }

    // DISPLAY ADD MEMBER FORM
    @GetMapping("/members/new")
    public String showMemberForm(Model model) {

        model.addAttribute("member", new Member());
        return "member-form";
    }

    // SAVE MEMBER WITH VALIDATION
    @PostMapping("/members/save")
    public String saveMember(
            @Valid @ModelAttribute("member") Member member,
            BindingResult bindingResult) {

        // CHECK FOR DUPLICATE EMAIL
        if (member.getEmail() != null &&
                !member.getEmail().isBlank()) {

            String email = member.getEmail().trim();
            member.setEmail(email);

            if (member.getId() == null) {

                // NEW MEMBER
                if (memberRepository.existsByEmailIgnoreCase(email)) {

                    bindingResult.rejectValue(
                            "email",
                            "duplicate.email",
                            "This email address is already registered"
                    );
                }

            } else {

                // EXISTING MEMBER
                if (memberRepository
                        .existsByEmailIgnoreCaseAndIdNot(
                                email, member.getId())) {

                    bindingResult.rejectValue(
                            "email",
                            "duplicate.email",
                            "This email address is already registered"
                    );
                }
            }
        }

        // RETURN TO FORM IF VALIDATION FAILS
        if (bindingResult.hasErrors()) {
            return "member-form";
        }

        // SAVE VALID MEMBER
        memberRepository.save(member);

        return "redirect:/members";
    }

    // DISPLAY EDIT MEMBER FORM
    @GetMapping("/members/edit/{id}")
    public String editMember(
            @PathVariable Long id,
            Model model) {

        Member member = memberRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid member ID: " + id));

        model.addAttribute("member", member);

        return "member-form";
    }

    // DELETE MEMBER SAFELY
    @PostMapping("/members/delete/{id}")
    public String deleteMember(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        // CHECK WHETHER MEMBER EXISTS
        if (!memberRepository.existsById(id)) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Member not found."
            );

            return "redirect:/members";
        }

        // CHECK FOR EXISTING BOOKINGS
        long bookingCount =
                bookingRepository.countByMember_Id(id);

        if (bookingCount > 0) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Cannot delete this member because they have existing bookings. Please cancel their bookings first."
            );

            return "redirect:/members";
        }

        // DELETE MEMBER
        memberRepository.deleteById(id);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Member deleted successfully!"
        );

        return "redirect:/members";
    }
}
