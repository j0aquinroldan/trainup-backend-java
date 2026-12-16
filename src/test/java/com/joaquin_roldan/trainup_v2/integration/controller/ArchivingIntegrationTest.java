package com.joaquin_roldan.trainup_v2.integration.controller;

import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseDTO;
import com.joaquin_roldan.trainup_v2.dtos.exercise.ExerciseRequest;
import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineDTO;
import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineRequest;
import com.joaquin_roldan.trainup_v2.dtos.routineExercise.CreateRoutineExerciseRequest;
import com.joaquin_roldan.trainup_v2.model.Difficulty;
import com.joaquin_roldan.trainup_v2.repository.ExerciseRepository;
import com.joaquin_roldan.trainup_v2.repository.ExerciseTrackingRepository;
import com.joaquin_roldan.trainup_v2.repository.RoutineExerciseRepository;
import com.joaquin_roldan.trainup_v2.service.ExerciseService;
import com.joaquin_roldan.trainup_v2.service.RoutineService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
class ArchivingIntegrationTest extends BaseIntegrationTest {
    @Autowired
    private ExerciseService exerciseService;
    @Autowired
    private RoutineService routineService;
    @Autowired
    private ExerciseRepository exerciseRepository;
    @Autowired
    private RoutineExerciseRepository routineExerciseRepository;
    @Autowired
    private ExerciseTrackingRepository exerciseTrackingRepository;

    private String adminToken;
    private ExerciseDTO exercise;
    private RoutineDTO routine;

    @Override
    @BeforeEach
    void setUp() {
        super.setUp();
        exerciseRepository.deleteAll();
        createAdmin();
        adminToken = login("admin@test.com", "pass");
        exercise = exerciseService.create(new ExerciseRequest("Push-up", "Description", "Chest"));
        RoutineDTO created = routineService.create(new RoutineRequest("Routine", "Description", "Strength", Difficulty.EASY));
        routine = routineService.addExercise(created.id(), new CreateRoutineExerciseRequest(exercise.id(), 3, 10, 1));
    }

    @Test
    void archivedRoutineAndExerciseRemainInHistoryButCannotBeFollowedAgain() {
        String userToken = register("user@test.com", "user", "pass");
        given().cookie("auth-token", userToken)
                .post("/api/users/routines/" + routine.id()).then().statusCode(200);

        given().cookie("auth-token", adminToken)
                .delete("/api/routines/" + routine.id()).then().statusCode(204);
        given().cookie("auth-token", adminToken)
                .delete("/api/exercises/" + exercise.id()).then().statusCode(204);

        assertNotNull(routineRepository.findById(routine.id()).orElseThrow().getDeletedAt());
        assertNotNull(exerciseRepository.findById(exercise.id()).orElseThrow().getDeletedAt());
        assertTrue(routineExerciseRepository.existsById(routine.exercises().get(0).ID()));
        assertEquals(1, routineTrackingRepository.count());

        given().cookie("auth-token", userToken).get("/api/routines").then()
                .statusCode(200).body("size()", is(0));
        given().cookie("auth-token", userToken).get("/api/exercises").then()
                .statusCode(200).body("size()", is(0));
        given().cookie("auth-token", userToken).get("/api/routines/" + routine.id()).then().statusCode(404);
        given().cookie("auth-token", userToken).get("/api/exercises/" + exercise.id()).then().statusCode(404);

        given().cookie("auth-token", userToken).get("/api/users/routines").then()
                .statusCode(200)
                .body("size()", is(1))
                .body("[0].routine.name", is("Routine"))
                .body("[0].routine.exercises[0].exercise.name", is("Push-up"));
        given().cookie("auth-token", userToken).queryParam("statuses", "PENDING")
                .get("/api/users/routines").then().statusCode(200).body("size()", is(1));

        String newUserToken = register("new@test.com", "newuser", "pass");
        given().cookie("auth-token", newUserToken)
                .post("/api/users/routines/" + routine.id()).then().statusCode(404);
        given().cookie("auth-token", newUserToken).get("/api/users/routines").then()
                .statusCode(200).body("size()", is(0));

        Long exerciseTrackingId = exerciseTrackingRepository.findAll().get(0).getId();
        given().cookie("auth-token", userToken)
                .patch("/api/exercise-trackings/" + exerciseTrackingId + "/complete").then().statusCode(200);
        given().cookie("auth-token", userToken).queryParam("statuses", "COMPLETED")
                .get("/api/users/routines").then().statusCode(200).body("size()", is(1));

        Long trackingId = routineTrackingRepository.findAll().get(0).getId();
        given().cookie("auth-token", userToken).delete("/api/users/routines/" + trackingId)
                .then().statusCode(204);
        given().cookie("auth-token", userToken).post("/api/users/routines/" + routine.id())
                .then().statusCode(404);
    }

    @Test
    void exerciseCannotBeArchivedWhileAnyActiveRoutineUsesIt() {
        RoutineDTO another = routineService.create(new RoutineRequest("Another", "Description", "Strength", Difficulty.EASY));
        routineService.addExercise(another.id(), new CreateRoutineExerciseRequest(exercise.id(), 3, 10, 1));

        given().cookie("auth-token", adminToken).delete("/api/exercises/" + exercise.id()).then()
                .statusCode(409).body("error", is("RESOURCE_IN_USE"));
        given().cookie("auth-token", adminToken).delete("/api/routines/" + routine.id()).then().statusCode(204);
        given().cookie("auth-token", adminToken).delete("/api/exercises/" + exercise.id()).then().statusCode(409);
        assertNull(exerciseRepository.findById(exercise.id()).orElseThrow().getDeletedAt());

        given().cookie("auth-token", adminToken).delete("/api/routines/" + another.id()).then().statusCode(204);
        given().cookie("auth-token", adminToken).delete("/api/exercises/" + exercise.id()).then().statusCode(204);
    }

    @Test
    void removingTheRelationAllowsArchivingButArchivedExercisesCannotBeAddedAgain() {
        given().cookie("auth-token", adminToken)
                .delete("/api/routines/" + routine.id() + "/exercises/" + routine.exercises().get(0).ID())
                .then().statusCode(204);
        given().cookie("auth-token", adminToken).delete("/api/exercises/" + exercise.id()).then().statusCode(204);

        given().cookie("auth-token", adminToken).contentType("application/json")
                .body(new CreateRoutineExerciseRequest(exercise.id(), 3, 10, 1))
                .post("/api/routines/" + routine.id() + "/exercises").then().statusCode(400);
        given().cookie("auth-token", adminToken).delete("/api/exercises/" + exercise.id()).then().statusCode(404);
        given().cookie("auth-token", adminToken).contentType("application/json")
                .body(new ExerciseRequest("Updated", "Description", "Chest"))
                .patch("/api/exercises/" + exercise.id()).then().statusCode(404);
    }

    @Test
    void archivedRoutinesCannotBeEditedOrHaveTheirExercisesChanged() {
        given().cookie("auth-token", adminToken).delete("/api/routines/" + routine.id()).then().statusCode(204);
        given().cookie("auth-token", adminToken).delete("/api/routines/" + routine.id()).then().statusCode(404);
        given().cookie("auth-token", adminToken).contentType("application/json")
                .body(new RoutineRequest("Updated", "Description", "Strength", Difficulty.EASY))
                .patch("/api/routines/" + routine.id()).then().statusCode(404);
        given().cookie("auth-token", adminToken).contentType("application/json")
                .body(new CreateRoutineExerciseRequest(exercise.id(), 3, 10, 1))
                .post("/api/routines/" + routine.id() + "/exercises").then().statusCode(404);

        String relationPath = "/api/routines/" + routine.id() + "/exercises/" + routine.exercises().get(0).ID();
        given().cookie("auth-token", adminToken).contentType("application/json")
                .body("{\"sets\": 5}").patch(relationPath).then().statusCode(404);
        given().cookie("auth-token", adminToken).delete(relationPath).then().statusCode(404);
        assertTrue(routineExerciseRepository.existsById(routine.exercises().get(0).ID()));
    }
}
