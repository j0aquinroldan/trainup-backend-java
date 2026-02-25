package com.joaquin_roldan.trainup_v2.repository;

import com.joaquin_roldan.trainup_v2.dtos.routineTracking.RoutineTrackingDTO;
import com.joaquin_roldan.trainup_v2.model.Routine;
import com.joaquin_roldan.trainup_v2.model.RoutineTracking;
import com.joaquin_roldan.trainup_v2.model.WorkoutStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import java.util.Collection;
import java.util.List;

public interface RoutineTrackingRepository extends JpaRepository<RoutineTracking, Long> {

    @Modifying
    @Query("DELETE FROM RoutineTracking rt WHERE rt.id= :id AND rt.user.id = :userId")
    int deleteByIdAndUserId(Long id, Long userId);

    RoutineTracking routine(Routine routine);

    List<RoutineTrackingDTO> findRoutineTrackingsByUserIdAndStatusIn(Long userId, Collection<WorkoutStatus> statuses);

    List<RoutineTracking> findRoutineTrackingsByUserId(Long userId);
}
