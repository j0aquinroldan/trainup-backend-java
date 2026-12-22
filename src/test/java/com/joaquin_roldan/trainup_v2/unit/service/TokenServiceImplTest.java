package com.joaquin_roldan.trainup_v2.unit.service;

import com.joaquin_roldan.trainup_v2.dtos.user.UserDTO;
import com.joaquin_roldan.trainup_v2.exceptions.MissingTokenException;
import com.joaquin_roldan.trainup_v2.model.Role;
import com.joaquin_roldan.trainup_v2.service.impl.TokenServiceImpl;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TokenServiceImplTest {

    TokenServiceImpl tokenService = new TokenServiceImpl();

    @BeforeEach
    void setup(){
        ReflectionTestUtils.setField(tokenService, "secretKey", "c2VjcmV0a2V5cGFyYXRlc3RzanVuaXRtdXlsYXJnYXBhcmFxdWVmdW5jaW9uZQ==");
        ReflectionTestUtils.setField(tokenService, "expirationTime",  1);
    }

    @Test
    void generateToken_shouldGenerateValidTokenWithCorrectEmail(){
        UserDTO userdto = new UserDTO(1L,
                "user",
                "user@mail.com",
                Role.USER,
                List.of()) ;
        String token = tokenService.generateToken(userdto);

        assertDoesNotThrow(()->tokenService.validateToken(token));
        assertEquals("user@mail.com", tokenService.extractEmail(token));
    }

    @Test
    void validateToken_shouldThrowExpiredJwtException_whenExpired(){
       assertThrows(ExpiredJwtException.class,
                ()-> tokenService.validateToken("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c3VhcmlvQHRlc3QuY29tIiwiaWF0IjoxNzAwMDAwMDAwLCJleHAiOjE3MDAwMDAwMDF9.-hDj8sQjbQCXMjcBy1mtd4u1eayAAEYMAJAT8v5Agbs"));
    }

    @Test
    void validateToken_shouldThrowMissingTokenException_whenTokenIsNull(){
        assertThrows(MissingTokenException.class,
                ()-> tokenService.validateToken(null));
    }

    @Test
    void validateToken_shouldThrowMalformedJwtException_whenTokenIsMalformed(){
       assertThrows(MalformedJwtException.class,
                ()-> tokenService.validateToken("malformed.token"));
    }

        @Test
        void validateToken_shouldThrowSignatureException_whenSignatureIsInvalid(){
            UserDTO userdto = new UserDTO(1L,
                    "user",
                    "user@mail.com",
                    Role.USER,
                    List.of()) ;
            String validToken = tokenService.generateToken(userdto);

            int signatureStart = validToken.lastIndexOf('.') + 1;
            char firstSignatureChar = validToken.charAt(signatureStart);
            char corruptedChar = (firstSignatureChar == 'A') ? 'B' : 'A';
            String corruptedToken = validToken.substring(0, signatureStart)
                    + corruptedChar
                    + validToken.substring(signatureStart + 1);

            assertThrows(SignatureException.class,
                    ()-> tokenService.validateToken(corruptedToken));
        }


    @Test
    void validateToken_shouldThrowSignatureException_whenSignatureChanged(){
        UserDTO userdto = new UserDTO(1L,
                "user",
                "user@mail.com",
                Role.USER,
                List.of()) ;
        String token = tokenService.generateToken(userdto);

        ReflectionTestUtils.setField(tokenService, "secretKey", "c2VjcmV0a2V5cGFyYXRlc3RzanVuaXRtdXlsYXJnYXBhcmFxdWVmdW5jaW9uQR==");

        assertThrows(SignatureException.class,
                ()-> tokenService.validateToken(token));
    }
}
