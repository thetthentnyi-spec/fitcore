
package com.fitcore.member;

import com.fitcore.booking.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MemberService {

    private final MemberRepository memberRepository;
    private final BookingRepository bookingRepository;

    public MemberService(
            MemberRepository memberRepository,
            BookingRepository bookingRepository) {

        this.memberRepository = memberRepository;
        this.bookingRepository = bookingRepository;
    }

    // RETRIEVE ALL MEMBERS
    @Transactional(readOnly = true)
    public List<Member> findAll() {
        return memberRepository.findAll();
    }

    // RETRIEVE MEMBER BY ID
    @Transactional(readOnly = true)
    public Member findById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() ->
                        new MemberNotFoundException(
                                "Member not found: " + id));
    }

    // CHECK DUPLICATE EMAIL
    public boolean isDuplicateEmail(String email, Long id) {

        if (id == null) {
            return memberRepository
                    .existsByEmailIgnoreCase(email.trim());
        }

        return memberRepository
                .existsByEmailIgnoreCaseAndIdNot(
                        email.trim(), id);
    }

    // CREATE MEMBER
    public Member create(MemberApiRequest request) {

        Member member = new Member();

        applyRequest(member, request);

        return save(member);
    }

    // UPDATE MEMBER
    public Member update(Long id, MemberApiRequest request) {

        Member member = findById(id);

        applyRequest(member, request);

        return save(member);
    }

    // SAVE MEMBER
    public Member save(Member member) {

        if (member.getId() != null) {
            findById(member.getId());
        }

        String email = member.getEmail().trim();

        if (isDuplicateEmail(email, member.getId())) {
            throw new IllegalArgumentException(
                    "This email address is already registered");
        }

        member.setEmail(email);

        return memberRepository.save(member);
    }

    // DELETE MEMBER SAFELY
    public void delete(Long id) {

        Member member = findById(id);

        if (bookingRepository.countByMember_Id(id) > 0) {

            throw new IllegalStateException(
                    "Cannot delete this member because they have existing bookings. Please cancel their bookings first.");
        }

        memberRepository.delete(member);
    }

    // MAP REQUEST DTO TO ENTITY
    private void applyRequest(
            Member member,
            MemberApiRequest request) {

        member.setFirstName(request.firstName());
        member.setLastName(request.lastName());
        member.setEmail(request.email());
        member.setPhone(request.phone());
    }

    // CUSTOM NOT FOUND EXCEPTION
    public static class MemberNotFoundException
            extends RuntimeException {

        public MemberNotFoundException(String message) {
            super(message);
        }
    }
}
