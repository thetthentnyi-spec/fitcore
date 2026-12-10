
package com.fitcore.member;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

@RestController
@RequestMapping("/api/members")
public class MemberApiController {

    private final MemberService memberService;

    public MemberApiController(MemberService memberService) {
        this.memberService = memberService;
    }

    // GET ALL MEMBERS
    @GetMapping
    public ResponseEntity<List<MemberApiResponse>> getAllMembers() {

        List<MemberApiResponse> members = memberService.findAll()
                .stream()
                .map(MemberApiResponse::fromEntity)
                .toList();

        return ResponseEntity.ok(members);
    }

    // GET MEMBER BY ID
    @GetMapping("/{id}")
    public ResponseEntity<MemberApiResponse> getMember(
            @PathVariable Long id) {

        Member member = memberService.findById(id);

        return ResponseEntity.ok(
                MemberApiResponse.fromEntity(member));
    }

    // CREATE MEMBER
    @PostMapping
    public ResponseEntity<MemberApiResponse> createMember(
            @Valid @RequestBody MemberApiRequest request) {

        Member member = memberService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(MemberApiResponse.fromEntity(member));
    }

    // UPDATE MEMBER
    @PutMapping("/{id}")
    public ResponseEntity<MemberApiResponse> updateMember(
            @PathVariable Long id,
            @Valid @RequestBody MemberApiRequest request) {

        Member member = memberService.update(id, request);

        return ResponseEntity.ok(
                MemberApiResponse.fromEntity(member));
    }

    // DELETE MEMBER
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMember(
            @PathVariable Long id) {

        memberService.delete(id);

        return ResponseEntity.noContent().build();
    }

    // HANDLE MEMBER NOT FOUND
    @ExceptionHandler(MemberService.MemberNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(
            MemberService.MemberNotFoundException ex) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }

    // HANDLE DUPLICATE EMAIL
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(
            IllegalArgumentException ex) {

        return ResponseEntity.badRequest()
                .body(Map.of(
                        "error",
                        "Invalid member data or duplicate email."
                ));
    }

    // HANDLE MEMBERS WITH EXISTING BOOKINGS
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleConflict(
            IllegalStateException ex) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of(
                        "error",
                        "Member cannot be deleted while related bookings exist."
                ));
    }

    // HANDLE DTO VALIDATION ERRORS
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(),
                        error.getDefaultMessage()));

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("status", 400);
        response.put("error", "Validation failed");
        response.put("fields", errors);

        return ResponseEntity.badRequest().body(response);
    }

    // HANDLE INVALID JSON
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleInvalidJson(
            HttpMessageNotReadableException ex) {

        return ResponseEntity.badRequest()
                .body(Map.of(
                        "error",
                        "Invalid JSON request body."
                ));
    }

    // HANDLE INVALID MEMBER ID FORMAT
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> handleInvalidId(
            MethodArgumentTypeMismatchException ex) {

        return ResponseEntity.badRequest()
                .body(Map.of(
                        "error",
                        "Member ID must be a valid number."
                ));
    }
}
