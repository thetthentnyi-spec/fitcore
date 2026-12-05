package com.fitcore.attendance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository
        extends JpaRepository<Attendance, Long> {

    // FIND ATTENDANCE FOR A SPECIFIC BOOKING AND DATE
    Optional<Attendance> findByBooking_IdAndSessionDate(
            Long bookingId,
            LocalDate sessionDate
    );

    // FIND ATTENDANCE RECORDS FOR A CLASS SESSION
    List<Attendance> findByBooking_GymClass_IdAndSessionDate(
            Long gymClassId,
            LocalDate sessionDate
    );

    // COUNT ATTENDANCE BY STATUS
    long countByBooking_GymClass_IdAndSessionDateAndStatus(
            Long gymClassId,
            LocalDate sessionDate,
            AttendanceStatus status
    );

    // CHECK WHETHER A BOOKING HAS ATTENDANCE HISTORY
    boolean existsByBooking_Id(Long bookingId);
}