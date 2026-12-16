package com.joaquin_roldan.trainup_v2.model;


import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="routines")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class Routine {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private String category;
    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @OneToMany(mappedBy = "routine", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderInRoutine ASC")
    @Builder.Default
    private List<RoutineExercise> exercises = new ArrayList<>();

    public void addExercise(RoutineExercise exercise){
        this.exercises.add(exercise);
    }

}
