package com.joaquin_roldan.trainup_v2.repository;

import com.joaquin_roldan.trainup_v2.model.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExerciseRepository extends JpaRepository<Exercise,Long> {
    List<Exercise> findAllByDeletedAtIsNull();

    Optional<Exercise> findByIdAndDeletedAtIsNull(Long id);

    boolean existsByName(String name);
}
