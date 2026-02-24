package com.joaquin_roldan.trainup_v2.repository;

import com.joaquin_roldan.trainup_v2.model.Routine;
import com.joaquin_roldan.trainup_v2.model.RoutineTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface RoutineTrackingRepository extends JpaRepository<RoutineTracking, Long> {

    @Modifying
    @Query("DELETE FROM RoutineTracking rt WHERE rt.id= :id AND rt.user.id = :userId")
    int deleteByIdAndUserId(Long id, Long userId);

    RoutineTracking routine(Routine routine);
}
