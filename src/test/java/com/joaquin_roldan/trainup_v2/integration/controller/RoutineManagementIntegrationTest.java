package com.joaquin_roldan.trainup_v2.integration.controller;

import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineDTO;
import com.joaquin_roldan.trainup_v2.dtos.routine.RoutineRequest;
import com.joaquin_roldan.trainup_v2.dtos.user.LoginRequestDTO;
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
    void adminShouldCreateRoutine(){
        RoutineRequest request = new RoutineRequest("test","desc","cat", Difficulty.EASY);

        var loginRequest = new LoginRequestDTO("admin@test.com", "pass");

        String cookie = given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .cookie("auth-token")
                .extract()
                .cookie("auth-token");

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
    void userFollow(){
        RoutineRequest request = new RoutineRequest("test","desc","cat", Difficulty.EASY);

        var loginRequest = new LoginRequestDTO("admin@test.com", "pass");

        String cookie = given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .cookie("auth-token")
                .extract()
                .cookie("auth-token");

        RoutineDTO routineDTO =
                given()
                .contentType(ContentType.JSON)
                .cookie("auth-token", cookie)
                .body(request)
        .when()
                .post("/api/routines")
        .then()
                .statusCode(201)
                .extract()
                .as(RoutineDTO.class);


        String token = createUserAndLogin("user@test.com","user", "pass");

        UserDTO userDTO=
                given()
                        .contentType(ContentType.JSON)
                        .cookie("auth-token", cookie)
                        .body(request)
                        .when()
                        .get("/api/users/me")
                        .then()
                        .statusCode(200)
                        .extract()
                        .as(UserDTO.class);

        given()
                .cookie("auth-token", token)
            .when()
                .post(String.format("/api/users/%d/routines/%d",userDTO.id(), routineDTO.id()))
            .then()
                .statusCode(200);

    }

}
