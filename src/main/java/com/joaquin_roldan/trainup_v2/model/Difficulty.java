package com.joaquin_roldan.trainup_v2.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Difficulty {
    EASY, MEDIUM, HARD;

    @JsonCreator
    public static Difficulty fromString(String value) {
        if (value == null) return null;
        try {
            return Difficulty.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid difficulty: " + value);
        }
    }
}
