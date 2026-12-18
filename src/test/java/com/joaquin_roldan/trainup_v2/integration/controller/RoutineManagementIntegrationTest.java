package com.joaquin_roldan.trainup_v2.integration.controller;

import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineDTO;
import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineRequest;
import com.joaquin_roldan.trainup_v2.dtos.user.UserDTO;
import com.joaquin_roldan.trainup_v2.model.Difficulty;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import static io.restassured.RestAssured.given;

@ActiveProfiles("test")
public class RoutineManagementIntegrationTest extends BaseIntegrationTest {

    @Override
    @BeforeEach
    void setUp(){
        super.setUp();
        createAdmin();
    }

    @Test
    void adminShouldCreateRoutineWhenAuthenticated(){
        RoutineRequest request = new RoutineRequest("test","desc","cat", Difficulty.EASY);

        String cookie = login("admin@test.com", "pass");

        given()
                .contentType(ContentType.JSON)
                .cookie("auth-token", cookie)
                .body(request)
        .when()
                .post("/api/routines")
        .then()
                .statusCode(201);
    }

    @Test
    void userShouldFollowRoutineWhenAuthenticated(){
        RoutineRequest request = new RoutineRequest("test","desc","cat", Difficulty.EASY);

        String adminToken = login("admin@test.com", "pass");

        RoutineDTO routineDTO =
                given()
                .contentType(ContentType.JSON)
                .cookie("auth-token", adminToken)
                .body(request)
        .when()
                .post("/api/routines")
        .then()
                .statusCode(201)
                .extract()
                .as(RoutineDTO.class);

        String userToken = register("user@test.com","user", "pass");

        UserDTO userDTO=
                given()
                        .contentType(ContentType.JSON)
                        .cookie("auth-token", userToken)
                        .when()
                        .get("/api/users/me")
                        .then()
                        .statusCode(200)
                        .extract()
                        .as(UserDTO.class);

        given()
                .cookie("auth-token", userToken)
            .when()
                .post(String.format("/api/users/routines/%d", routineDTO.id()))
            .then()
                .statusCode(200);

    }

}
