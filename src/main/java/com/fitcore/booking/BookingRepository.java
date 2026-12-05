package com.fitcore.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository
        extends JpaRepository<Booking, Long> {

    // Check whether a member already booked a class
    boolean existsByMember_IdAndGymClass_Id(
            Long memberId,
            Long gymClassId
    );

    // Count bookings for a gym class
    long countByGymClass_Id(Long gymClassId);

    // Count bookings for a member
    long countByMember_Id(Long memberId);

    // Retrieve all bookings for a specific gym class
    List<Booking> findByGymClass_Id(Long gymClassId);
}