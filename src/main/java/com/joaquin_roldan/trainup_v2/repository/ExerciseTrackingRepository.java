package com.joaquin_roldan.trainup_v2.repository;

import com.joaquin_roldan.trainup_v2.model.ExerciseTracking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExerciseTrackingRepository extends JpaRepository<ExerciseTracking, Long> {
    List<ExerciseTracking> findAllByRoutineTracking_Id(Long routineTrackingId);
}
