
package com.fitcore.member;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    // DISPLAY ALL MEMBERS
    @GetMapping("/members")
    public String listMembers(Model model) {

        model.addAttribute("members", memberService.findAll());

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

        if (member.getEmail() != null &&
                !member.getEmail().isBlank()) {

            String email = member.getEmail().trim();
            member.setEmail(email);

            if (memberService.isDuplicateEmail(
                    email, member.getId())) {

                bindingResult.rejectValue(
                        "email",
                        "duplicate.email",
                        "This email address is already registered"
                );
            }
        }

        // RETURN TO FORM IF VALIDATION FAILS
        if (bindingResult.hasErrors()) {
            return "member-form";
        }

        try {

            memberService.save(member);

        } catch (MemberService.MemberNotFoundException ex) {

            bindingResult.reject(
                    "member.notFound",
                    "Member not found."
            );

            return "member-form";

        } catch (IllegalArgumentException ex) {

            bindingResult.rejectValue(
                    "email",
                    "duplicate.email",
                    ex.getMessage()
            );

            return "member-form";
        }

        return "redirect:/members";
    }

    // DISPLAY EDIT MEMBER FORM
    @GetMapping("/members/edit/{id}")
    public String editMember(
            @PathVariable Long id,
            Model model) {

        Member member;

        try {
            member = memberService.findById(id);
        } catch (MemberService.MemberNotFoundException ex) {
            throw new IllegalArgumentException(
                    "Invalid member ID: " + id);
        }

        model.addAttribute("member", member);

        return "member-form";
    }

    // DELETE MEMBER SAFELY
    @PostMapping("/members/delete/{id}")
    public String deleteMember(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            memberService.delete(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Member deleted successfully!"
            );

        } catch (MemberService.MemberNotFoundException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Member not found."
            );

        } catch (IllegalStateException ex) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    ex.getMessage()
            );
        }

        return "redirect:/members";
    }
}
