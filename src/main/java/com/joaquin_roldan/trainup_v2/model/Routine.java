package com.joaquin_roldan.trainup_v2.model;


import jakarta.persistence.*;
import lombok.*;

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

    private String goal;
    private String category;
    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;

    @Builder
    public Routine(String goal, String category, Difficulty difficulty, String name) {
        this.goal = goal;
        this.category = category;
        this.difficulty = difficulty;
        this.name = name;
    }
}
