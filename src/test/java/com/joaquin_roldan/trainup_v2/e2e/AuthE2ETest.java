package com.joaquin_roldan.trainup_v2.e2e;

import com.joaquin_roldan.trainup_v2.dtos.user.CreateUserDto;
import com.joaquin_roldan.trainup_v2.dtos.user.LoginRequestDTO;
import com.joaquin_roldan.trainup_v2.exceptions.ErrorDTO;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ActiveProfiles("test")
public class AuthE2ETest extends BaseE2ETest{

    @Test
    void register_returns200andAuthTokenCookie(){
        var request = new CreateUserDto("testR@test.com", "testR", "pass");

        given()
                .contentType(ContentType.JSON)
                .body(request)
        .when()
                .post("/api/auth/register")
        .then()
                .statusCode(200)
                .cookie("auth-token");
    }

    @Test
    void login_returns200andAuthTokenCookie_whenCredentialsAreValid(){
        createUser("login@test.com","login", "pass");
        var request = new LoginRequestDTO("login@test.com", "pass");

        given()
                .contentType(ContentType.JSON)
                .body(request)
        .when()
                .post("/api/auth/login")
        .then()
                .statusCode(200)
                .cookie("auth-token");
    }

    @Test
    void login_returns401_whenPasswordIsInvalid(){
        createUser("login@test.com","login", "pass");

        var request = new LoginRequestDTO("login@test.com", "wrong");

        var response = given()
                .contentType(ContentType.JSON)
                .body(request)
        .when()
                .post("/api/auth/login")
        .then()
                .statusCode(401)
                .extract()
                .as(ErrorDTO.class);

        assertEquals(401, response.status());
        assertEquals("INVALID_CREDENTIALS", response.error());
        assertEquals("Invalid username or password", response.message());
        assertEquals("/api/auth/login", response.path());
    }
    @Test
    void login_returns401_whenEmailIsInvalid(){
        createUser("login@test.com","login", "pass");

        var request = new LoginRequestDTO("aaaa@test.com", "wrong");

        var response = given()
                .contentType(ContentType.JSON)
                .body(request)
        .when()
                .post("/api/auth/login")
        .then()
                .statusCode(401)
                .extract()
                .as(ErrorDTO.class);

        assertEquals(401, response.status());
        assertEquals("INVALID_CREDENTIALS", response.error());
        assertEquals("Invalid username or password", response.message());
        assertEquals("/api/auth/login", response.path());
    }

    @Test
    void logoutTest(){
        String token = createUserAndLogin("logout@test.com", "logout", "pass");

        var response = given()
                .cookie("auth-token", token)
                .contentType(ContentType.JSON)
        .when()
                .post("/api/auth/logout")
        .then()
                .statusCode(200)
                .cookie("auth-token")
                .extract()
                .response();

        var cookie = response.getDetailedCookie("auth-token");

        assertTrue(cookie.getValue().isBlank());
        assertEquals(0, cookie.getMaxAge());
    }


    @Test
    void completeAuthFlow(){
        var request = new CreateUserDto("auth@test.com", "auth", "pass");

        given()
                .contentType(ContentType.JSON)
                .body(request)
        .when()
                .post("/api/auth/register")
        .then()
                .statusCode(200)
                .cookie("auth-token");

        var loginRequest = new LoginRequestDTO("auth@test.com", "pass");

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
                .cookie("auth-token",cookie)
        .when()
                .get("/api/users/me")
        .then()
                .statusCode(200);
    }
}
