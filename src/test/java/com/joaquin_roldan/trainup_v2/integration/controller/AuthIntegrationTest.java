package com.joaquin_roldan.trainup_v2.integration.controller;

import com.joaquin_roldan.trainup_v2.dtos.user.CreateUserDto;
import com.joaquin_roldan.trainup_v2.dtos.user.LoginRequestDTO;
import com.joaquin_roldan.trainup_v2.exceptions.ErrorDTO;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ActiveProfiles("test")
public class AuthIntegrationTest extends BaseIntegrationTest {

    @Test
    void register_returns200andAuthTokenCookie(){
        var request = new CreateUserDto("testR@test.com", "testR", "pass");

        var response = given()
                .contentType(ContentType.JSON)
                .body(request)
        .when()
                .post("/api/auth/register")
        .then()
                .statusCode(200)
                .cookie("auth-token")
                .extract()
                .response();

        assertEquals(900, response.getDetailedCookie("auth-token").getMaxAge());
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
    void logout_returns200andClearsAuthTokenCookie_whenAuthenticated(){
        String token = register("logout@test.com", "logout", "pass");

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

        assertTrue(response.getDetailedCookie("auth-token").getValue().isBlank());
        var setCookieHeader = response.getHeader("Set-Cookie");
        var expiry = Arrays.stream(setCookieHeader.split(";"))
                .map(String::trim)
                .filter(attribute -> attribute.startsWith("Expires="))
                .map(attribute -> attribute.substring("Expires=".length()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Logout cookie has no expiry"));
        assertTrue(ZonedDateTime.parse(expiry, DateTimeFormatter.RFC_1123_DATE_TIME)
                .isBefore(ZonedDateTime.now()));
    }


}
