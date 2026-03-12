package com.joaquin_roldan.trainup_v2.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;


@Entity
@Table(name="routine_trackings")
@Getter
@Setter
@NoArgsConstructor
public class RoutineTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Setter(AccessLevel.NONE)
    private Long id;

    @ManyToOne
    @JoinColumn(name="user_id")
//    @Setter(AccessLevel.NONE)
    private User user;

    @ManyToOne
    @JoinColumn(name="routine_id")
    @Setter(AccessLevel.NONE)
    private Routine routine;

    private LocalDateTime startDate;

    private LocalDateTime completionDate;

    @OneToMany(mappedBy = "routineTracking", cascade = CascadeType.ALL)
    private List<ExerciseTracking> exercises;

    private WorkoutStatus status;

    @Builder
    public RoutineTracking(Routine routine, User user) {
        this.routine = routine;
        this.user = user;
        this.startDate = LocalDateTime.now();
        this.exercises = routine.getExercises().stream().map(e-> new ExerciseTracking(this, e)).toList();
        this.status =WorkoutStatus.PENDING;
    }

    public void updateStatus(){
        for(ExerciseTracking exercise:exercises){
            if (exercise.isCompleted()) {
                status = WorkoutStatus.IN_PROGRESS;
            }else {
                return;
            }
        }
        this.completionDate=LocalDateTime.now();
        this.status =WorkoutStatus.COMPLETED;
    }
}
