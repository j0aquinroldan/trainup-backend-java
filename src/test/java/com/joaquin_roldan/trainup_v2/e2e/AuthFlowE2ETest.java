package com.joaquin_roldan.trainup_v2.e2e;

import com.joaquin_roldan.trainup_v2.base.BaseContainerTest;
import com.joaquin_roldan.trainup_v2.dtos.user.CreateUserDto;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static io.restassured.RestAssured.given;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class AuthFlowE2ETest extends BaseContainerTest {

    @LocalServerPort
    int port;

    @BeforeEach
    void setup() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
    }
    @Test
    void registrationShouldAllowAccessToCurrentUserWithAuthToken(){
        var request = new CreateUserDto("auth@test.com", "auth", "pass");

        String cookie = given()
                .contentType(ContentType.JSON)
                .body(request)
        .when()
                .post("api/auth/register")
        .then()
                .statusCode(200)
                .cookie("auth-token")
                .extract()
                .cookie("auth-token");


        given()
                .contentType(ContentType.JSON)
                .cookie("auth-token",cookie)
            .when()
                .get("api/users/me")
            .then()
                .statusCode(200);
    }
}
