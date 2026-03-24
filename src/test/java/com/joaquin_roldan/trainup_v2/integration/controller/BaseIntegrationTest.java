package com.joaquin_roldan.trainup_v2.integration.controller;


import com.joaquin_roldan.trainup_v2.base.BaseContainerTest;
import com.joaquin_roldan.trainup_v2.dtos.user.CreateUserDto;
import com.joaquin_roldan.trainup_v2.dtos.user.LoginRequestDTO;
import com.joaquin_roldan.trainup_v2.model.User;
import com.joaquin_roldan.trainup_v2.repository.RoutineRepository;
import com.joaquin_roldan.trainup_v2.repository.RoutineTrackingRepository;
import com.joaquin_roldan.trainup_v2.repository.UserRepository;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import static io.restassured.RestAssured.given;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
public class BaseIntegrationTest extends BaseContainerTest {
    @LocalServerPort
    protected int port;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected RoutineRepository routineRepository;

    @Autowired
    protected RoutineTrackingRepository routineTrackingRepository;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;

        routineTrackingRepository.deleteAll();
        routineRepository.deleteAll();
        userRepository.deleteAll();
    }

    protected String register(String email, String username, String pass){

        return given()
                .contentType(ContentType.JSON)
                .body(new CreateUserDto(email,username, pass))
                .when()
                .post("/api/auth/register")
                .then()
                .statusCode(200)
                .extract()
                .cookie("auth-token");
    }

    protected void createUser(String email, String username, String pass) {
        userRepository.save(User.builder()
                .displayName(username)
                .email(email)
                .password(passwordEncoder.encode(pass))
                .build());
    }


    protected String login(String email, String password) {
        var loginRequest = new LoginRequestDTO(email, password);

        return given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .cookie("auth-token")
                .extract()
                .cookie("auth-token");
    }

    protected void createAdmin() {
        jdbcTemplate.execute("""
            INSERT INTO users (id, display_name, email, password, role, created_at)
            VALUES (
                nextval('users_seq'),
                'admin',
                'admin@test.com',
                '$2a$12$.E2XcSSJ4Yh4c2b3yFziV.essPccuFsr2yU5Urk3YPvxtEdjlPV9K',
                'ADMIN',
                NOW()
            )
        """);
    }


}
