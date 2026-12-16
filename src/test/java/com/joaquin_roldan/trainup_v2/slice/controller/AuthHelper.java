package com.joaquin_roldan.trainup_v2.slice.controller;

import com.joaquin_roldan.trainup_v2.model.User;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;

public class AuthHelper {

    public static Authentication getAuth() {
        User user = User.builder().id(1L).build();
        return new UsernamePasswordAuthenticationToken(
                user,
                null,
                List.of()
        );
    }
}
