
package com.fitcore.gymclass;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GymClassRepository extends JpaRepository<GymClass, Long> {

    // Find all classes assigned to a specific trainer
    List<GymClass> findByAssignedTrainer_Id(Long trainerId);

    // Count classes assigned to a specific trainer
    long countByAssignedTrainer_Id(Long trainerId);

    // Check whether a trainer has assigned classes
    boolean existsByAssignedTrainer_Id(Long trainerId);

    // Find classes that do not have an assigned trainer
    List<GymClass> findByAssignedTrainerIsNull();

}
