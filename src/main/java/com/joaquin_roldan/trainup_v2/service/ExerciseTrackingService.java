package com.joaquin_roldan.trainup_v2.service;

public interface ExerciseTrackingService {
    void complete(Long id, Long userID);

    void uncomplete(Long id, Long userID);
}
