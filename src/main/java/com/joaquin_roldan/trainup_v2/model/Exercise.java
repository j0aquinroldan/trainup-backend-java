package com.joaquin_roldan.trainup_v2.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="exercises")
@Getter
@Setter
@NoArgsConstructor
public class Exercise {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;
    private String description;
    private String muscle;

    @Builder
    public Exercise(String name, String description, String muscle) {
        this.name = name;
        this.description = description;
        this.muscle = muscle;
    }
}
