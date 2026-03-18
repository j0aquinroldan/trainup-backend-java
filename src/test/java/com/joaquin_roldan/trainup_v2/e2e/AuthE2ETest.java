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
                .log().all()
                .statusCode(200)
                .cookie("auth-token");
    }

    @Test
    void login_returns200andAuthTokenCookie_whenCredentialsAreValid(){
        var request = new LoginRequestDTO("test@test.com", "pass");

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
        var request = new LoginRequestDTO("test@test.com", "wrong");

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
        assertEquals("AUTH_REQUIRED", response.error());
        assertEquals("Full authentication is required to access this resource", response.message());
        assertEquals("/api/auth/login", response.path());
    }

    @Test
    void logoutTest(){
        var response = given()
                .spec(authSpec)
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
}
