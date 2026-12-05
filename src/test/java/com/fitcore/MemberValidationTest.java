package com.fitcore;

import com.fitcore.member.Member;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MemberValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    private Member createValidMember() {
        Member member = new Member();

        member.setFirstName("John");
        member.setLastName("Smith");
        member.setEmail("john@example.com");
        member.setPhone("0871234567");

        return member;
    }

    // TEST 1: Valid member details
    @Test
    void validMemberShouldPassValidation() {

        Member member = createValidMember();

        assertTrue(validator.validate(member).isEmpty());
    }

    // TEST 2: Empty first name
    @Test
    void blankFirstNameShouldFailValidation() {

        Member member = createValidMember();
        member.setFirstName("");

        assertFalse(
                validator.validateProperty(
                        member, "firstName"
                ).isEmpty()
        );
    }

    // TEST 3: Empty last name
    @Test
    void blankLastNameShouldFailValidation() {

        Member member = createValidMember();
        member.setLastName("");

        assertFalse(
                validator.validateProperty(
                        member, "lastName"
                ).isEmpty()
        );
    }

    // TEST 4: Invalid email address
    @Test
    void invalidEmailShouldFailValidation() {

        Member member = createValidMember();
        member.setEmail("invalid-email");

        assertFalse(
                validator.validateProperty(
                        member, "email"
                ).isEmpty()
        );
    }

    // TEST 5: Invalid phone number
    @Test
    void invalidPhoneShouldFailValidation() {

        Member member = createValidMember();
        member.setPhone("abcdef");

        assertFalse(
                validator.validateProperty(
                        member, "phone"
                ).isEmpty()
        );
    }

    // TEST 6: Empty email address
    @Test
    void blankEmailShouldFailValidation() {

        Member member = createValidMember();
        member.setEmail("");

        assertFalse(
                validator.validateProperty(
                        member, "email"
                ).isEmpty()
        );
    }
}