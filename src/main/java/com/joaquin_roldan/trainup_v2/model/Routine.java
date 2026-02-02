package com.joaquin_roldan.trainup_v2.model;


import com.joaquin_roldan.trainup_v2.exceptions.ResourceNotFoundException;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="routines")
@Getter
@Setter
@NoArgsConstructor
public class Routine {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(unique = true)
    private String name;

    private String description;
    private String category;
    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;

    @OneToMany(mappedBy = "routine", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderInRoutine ASC")
    private List<RoutineExercise> exercises = new ArrayList<>();

    @Builder
    public Routine(String name, String description, String category, Difficulty difficulty) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.difficulty = difficulty;
    }

    public void addExercise(RoutineExercise exercise){
        this.exercises.add(exercise);
    }

    public void updateExercise(Long exerciseID, Integer sets, Integer reps, Integer order){
        RoutineExercise exercise = this.exercises.stream()
                .filter(e->exerciseID.equals(e.getId()))
                .findFirst()
                .orElseThrow(()->new ResourceNotFoundException("Exercise not found in routine"));

        if (sets !=null) exercise.setSets(sets);
        if (reps!=null) exercise.setReps(reps);
        if (order!=null) exercise.setOrderInRoutine(order);
    }

    public void removeExercise(Long exerciseID){
        this.exercises.removeIf(e -> e.getId().equals(exerciseID));
    }
}
