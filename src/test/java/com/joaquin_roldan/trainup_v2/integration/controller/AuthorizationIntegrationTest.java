package com.joaquin_roldan.trainup_v2.integration.controller;

import com.joaquin_roldan.trainup_v2.model.Difficulty;
import com.joaquin_roldan.trainup_v2.model.Exercise;
import com.joaquin_roldan.trainup_v2.model.ExerciseTracking;
import com.joaquin_roldan.trainup_v2.model.Role;
import com.joaquin_roldan.trainup_v2.model.Routine;
import com.joaquin_roldan.trainup_v2.model.RoutineExercise;
import com.joaquin_roldan.trainup_v2.model.RoutineTracking;
import com.joaquin_roldan.trainup_v2.model.User;
import com.joaquin_roldan.trainup_v2.model.WorkoutStatus;
import com.joaquin_roldan.trainup_v2.repository.ExerciseRepository;
import com.joaquin_roldan.trainup_v2.repository.ExerciseTrackingRepository;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ActiveProfiles("test")
public class AuthorizationIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private ExerciseRepository exerciseRepository;

    @Autowired
    private ExerciseTrackingRepository exerciseTrackingRepository;

    private User owner;
    private String otherUserToken;

    @Override
    @BeforeEach
    void setUp(){
        super.setUp();
        register("owner@test.com", "owner", "pass");
        owner = userRepository.findByEmail("owner@test.com").orElseThrow();
        otherUserToken = register("other@test.com", "other", "pass");
    }

    @AfterEach
    void cleanUp(){
        routineTrackingRepository.deleteAll();
        routineRepository.deleteAll();
        exerciseRepository.deleteAll();
    }

    @Test
    void uncompleteExercise_returns403_whenTrackingBelongsToAnotherUser(){
        ExerciseTracking tracking = createExerciseTracking(true);
        String path = String.format("/api/exercise-trackings/%d/uncomplete", tracking.getId());

        given()
                .cookie("auth-token", otherUserToken)
        .when()
                .patch(path)
        .then()
                .statusCode(403)
                .body("status", equalTo(403))
                .body("error", equalTo("FORBIDDEN"))
                .body("path", equalTo(path));

        assertTrue(exerciseTrackingRepository.findById(tracking.getId()).orElseThrow().isCompleted());
        assertEquals(WorkoutStatus.COMPLETED, routineTrackingRepository
                .findById(tracking.getRoutineTracking().getId()).orElseThrow().getStatus());
    }

    @Test
    void completeExercise_returns403_whenTrackingBelongsToAnotherUser(){
        ExerciseTracking tracking = createExerciseTracking(false);
        String path = String.format("/api/exercise-trackings/%d/complete", tracking.getId());

        given()
                .cookie("auth-token", otherUserToken)
        .when()
                .patch(path)
        .then()
                .statusCode(403)
                .body("status", equalTo(403))
                .body("error", equalTo("FORBIDDEN"))
                .body("path", equalTo(path));

        assertFalse(exerciseTrackingRepository.findById(tracking.getId()).orElseThrow().isCompleted());
        assertEquals(WorkoutStatus.PENDING, routineTrackingRepository
                .findById(tracking.getRoutineTracking().getId()).orElseThrow().getStatus());
    }

    @Test
    void followRoutine_returns404_whenUserIdBelongsToAnotherUser(){
        Routine routine = createRoutine();

        given()
                .cookie("auth-token", otherUserToken)
        .when()
                .post(String.format("/api/users/%d/routines/%d", owner.getId(), routine.getId()))
        .then()
                .statusCode(404)
                .body("status", equalTo(404))
                .body("error", equalTo("NOT_FOUND"));

        assertFalse(routineTrackingRepository.existsByUserIdAndRoutineId(owner.getId(), routine.getId()));
        assertEquals(0, routineTrackingRepository.count());
    }

    @Test
    void getRoutineTrackings_returns404_whenUserIdBelongsToAnotherUser(){
        RoutineTracking tracking = routineTrackingRepository.save(new RoutineTracking(createRoutine(), owner));

        given()
                .cookie("auth-token", otherUserToken)
        .when()
                .get(String.format("/api/users/%d/routines", owner.getId()))
        .then()
                .statusCode(404)
                .body("status", equalTo(404))
                .body("error", equalTo("NOT_FOUND"));

        assertTrue(routineTrackingRepository.existsById(tracking.getId()));
    }

    @Test
    void unfollowRoutine_returns403_whenTrackingBelongsToAnotherUser(){
        RoutineTracking tracking = routineTrackingRepository.save(new RoutineTracking(createRoutine(), owner));
        String path = String.format("/api/users/routines/%d", tracking.getId());

        given()
                .cookie("auth-token", otherUserToken)
        .when()
                .delete(path)
        .then()
                .statusCode(403)
                .body("status", equalTo(403))
                .body("error", equalTo("FORBIDDEN"))
                .body("path", equalTo(path));

        RoutineTracking persisted = routineTrackingRepository.findById(tracking.getId()).orElseThrow();
        assertEquals(owner.getId(), persisted.getUser().getId());
        assertEquals(WorkoutStatus.PENDING, persisted.getStatus());
    }

    @Test
    void getUser_returns404_whenRequestedUserIsAnotherUser(){
        given()
                .cookie("auth-token", otherUserToken)
        .when()
                .get(String.format("/api/users/%d", owner.getId()))
        .then()
                .statusCode(404)
                .body("status", equalTo(404))
                .body("error", equalTo("NOT_FOUND"));
    }

    @Test
    void updateMe_keepsUserRole_whenRequestContainsAdminRole(){
        User user = userRepository.findByEmail("other@test.com").orElseThrow();
        assertEquals(Role.USER, user.getRole());

        given()
                .contentType(ContentType.JSON)
                .cookie("auth-token", otherUserToken)
                .body("""
                        {
                            "displayName": "edited",
                            "role": "ADMIN"
                        }
                        """)
        .when()
                .patch("/api/users/me")
        .then()
                .statusCode(200)
                .body("displayName", equalTo("edited"))
                .body("role", equalTo("USER"));

        User persisted = userRepository.findById(user.getId()).orElseThrow();
        assertEquals("edited", persisted.getDisplayName());
        assertEquals(Role.USER, persisted.getRole());
    }

    @Test
    void getRoutineTrackings_returns401_whenCookieIsMissing(){
        given()
        .when()
                .get("/api/users/routines")
        .then()
                .statusCode(401)
                .body("status", equalTo(401))
                .body("error", equalTo("UNAUTHENTICATED"))
                .body("path", equalTo("/api/users/routines"));
    }

    @Test
    void completeExercise_returns401_whenCookieIsMissing(){
        ExerciseTracking tracking = createExerciseTracking(false);
        String path = String.format("/api/exercise-trackings/%d/complete", tracking.getId());

        given()
        .when()
                .patch(path)
        .then()
                .statusCode(401)
                .body("status", equalTo(401))
                .body("error", equalTo("UNAUTHENTICATED"))
                .body("path", equalTo(path));

        assertFalse(exerciseTrackingRepository.findById(tracking.getId()).orElseThrow().isCompleted());
        assertEquals(WorkoutStatus.PENDING, routineTrackingRepository
                .findById(tracking.getRoutineTracking().getId()).orElseThrow().getStatus());
    }

    private Routine createRoutine(){
        return routineRepository.save(Routine.builder()
                .name("test")
                .description("desc")
                .category("cat")
                .difficulty(Difficulty.EASY)
                .build());
    }

    private ExerciseTracking createExerciseTracking(boolean completed){
        Exercise exercise = exerciseRepository.save(new Exercise("test", "desc", "muscle"));
        Routine routine = createRoutine();
        routine.addExercise(new RoutineExercise(routine, exercise, 10, 3, 1));
        routine = routineRepository.save(routine);

        RoutineTracking tracking = new RoutineTracking(routine, owner);
        tracking.getExercises().get(0).setCompleted(completed);
        if (completed) {
            tracking.updateStatus();
        }
        return routineTrackingRepository.save(tracking).getExercises().get(0);
    }
}
