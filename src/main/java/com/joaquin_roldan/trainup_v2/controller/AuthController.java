package com.joaquin_roldan.trainup_v2.controller;

import com.joaquin_roldan.trainup_v2.dtos.user.CreateUserDto;
import com.joaquin_roldan.trainup_v2.dtos.user.LoginRequestDTO;
import com.joaquin_roldan.trainup_v2.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    @Value("${application.security.cookie.name}")
    private String cookieName;
    @Value("${application.security.cookie.http-only}")
    private boolean httpOnly;
    @Value("${application.security.cookie.secure}")
    private boolean cookieSecure;
    @Value("${application.security.jwt.expiration}")
    private int tokenExpirationMinutes;
    @Value("${application.security.cookie.same-site}")
    private String sameSite;

    @PostMapping("/login")
    public ResponseEntity<Void> login(@RequestBody @Valid LoginRequestDTO requestDTO, HttpServletResponse response) {
        String token = authService.login(requestDTO);
        response.addCookie(createTokenCookie(token, tokenExpirationMinutes * 60));
        return ResponseEntity.ok().build();
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response ){
        response.addCookie(createTokenCookie("", 0));
        return ResponseEntity.ok().build();
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestBody @Valid CreateUserDto createUserDto, HttpServletResponse response) {
        String token = authService.register(createUserDto);
        response.addCookie(createTokenCookie(token, tokenExpirationMinutes * 60));
        return ResponseEntity.ok().build();
    }

    private Cookie createTokenCookie(String token, int age) {
        final Cookie cookie = new Cookie(cookieName, token);
        cookie.setHttpOnly(httpOnly);
        cookie.setSecure(cookieSecure);
        cookie.setPath("/");
        cookie.setMaxAge(age);
        cookie.setAttribute("SameSite", sameSite);
        return cookie;
    }
}
