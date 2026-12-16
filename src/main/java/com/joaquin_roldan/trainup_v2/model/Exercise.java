package com.joaquin_roldan.trainup_v2.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name="exercises")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder
public class Exercise {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;
    private String description;
    private String muscle;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    public Exercise(String name, String description, String muscle) {
        this.name = name;
        this.description = description;
        this.muscle = muscle;
    }
}
