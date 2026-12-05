
package com.fitcore.member;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MemberRepository
        extends JpaRepository<Member, Long> {

    // Check if an email is already registered
    boolean existsByEmailIgnoreCase(String email);

    // Check duplicate email while excluding the current member
    boolean existsByEmailIgnoreCaseAndIdNot(
            String email,
            Long id
    );
}
