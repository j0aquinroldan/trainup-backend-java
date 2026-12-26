package com.joaquin_roldan.trainup_v2.repository;

import com.joaquin_roldan.trainup_v2.model.Routine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoutineRepository extends JpaRepository<Routine,Long> {
    List<Routine> findAllByDeletedAtIsNull();

    Optional<Routine> findByIdAndDeletedAtIsNull(Long id);

    boolean existsByName(String name);
}
