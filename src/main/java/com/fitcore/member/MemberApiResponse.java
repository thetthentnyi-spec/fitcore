
package com.fitcore.member;

public record MemberApiResponse(

        Long id,
        String firstName,
        String lastName,
        String email,
        String phone

) {
    public static MemberApiResponse fromEntity(Member member) {

        return new MemberApiResponse(
                member.getId(),
                member.getFirstName(),
                member.getLastName(),
                member.getEmail(),
                member.getPhone()
        );
    }
}
