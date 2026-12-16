package com.joaquin_roldan.trainup_v2.repository;

import com.joaquin_roldan.trainup_v2.model.RoutineTracking;
import com.joaquin_roldan.trainup_v2.model.WorkoutStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;

public interface RoutineTrackingRepository extends JpaRepository<RoutineTracking, Long> {

    // Delete entities so JPA also removes their exercise trackings through the cascade.
    int deleteByIdAndUserId(Long id, Long userId);


    List<RoutineTracking> findRoutineTrackingsByUserIdAndStatusIn(Long userId, Collection<WorkoutStatus> statuses);

    List<RoutineTracking> findRoutineTrackingsByUserId(Long userId);

    boolean existsByUserIdAndRoutineId(Long userId, Long routineId);
}
