package com.joaquin_roldan.trainup_v2.exceptions;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.util.HtmlUtils;

import java.time.Instant;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorDTO> handleResourceNotFoundException(ResourceNotFoundException e, HttpServletRequest request){
        ErrorDTO error = new ErrorDTO(
                "NOT_FOUND",
                404,
                e.getMessage(),
                Instant.now(),
                HtmlUtils.htmlEscape(request.getRequestURI())
                );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(DuplicateFieldException.class)
    public ResponseEntity<ErrorDTO> handleDuplicateEmailException(DuplicateFieldException e, HttpServletRequest request){
        ErrorDTO error = new ErrorDTO(
                "DUPLICATE_FIELD",
                409,
                e.getMessage(),
                Instant.now(),
                HtmlUtils.htmlEscape(request.getRequestURI())
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorDTO> handleBadRequestException(BadRequestException e, HttpServletRequest request){
        ErrorDTO error = new ErrorDTO(
                "BAD_REQUEST",
                400,
                e.getMessage(),
                Instant.now(),
                HtmlUtils.htmlEscape(request.getRequestURI())
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorDTO> handleAccessDenied(AccessDeniedException e, HttpServletRequest request) {
        ErrorDTO error = new ErrorDTO(
                "FORBIDDEN",
                403,
                "You do not have permission to perform this operation",
                Instant.now(),
                HtmlUtils.htmlEscape(request.getRequestURI())
        );
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(error);
    }

    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ErrorDTO> handleExpired(ExpiredJwtException e, HttpServletRequest request) {
        ErrorDTO error = new ErrorDTO(
                "TOKEN_EXPIRED",
                401,
                "Expired token",
                Instant.now(),
                HtmlUtils.htmlEscape(request.getRequestURI())
        );
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(error);
    }

    @ExceptionHandler({SignatureException.class, MalformedJwtException.class})
    public ResponseEntity<ErrorDTO> handleMalformed(Exception e, HttpServletRequest request) {
        ErrorDTO error = new ErrorDTO(
                "TOKEN_INVALID",
                401,
                "The token provided is corrupt or invalid",
                Instant.now(),
                HtmlUtils.htmlEscape(request.getRequestURI())
        );
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(error);
    }

    @ExceptionHandler(MissingTokenException.class)
    public ResponseEntity<ErrorDTO> handleMissingTokenException(MissingTokenException e, HttpServletRequest request) {
        ErrorDTO error = new ErrorDTO(
                "TOKEN_MISSING",
                401,
                e.getMessage(),
                Instant.now(),
                HtmlUtils.htmlEscape(request.getRequestURI())
        );
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(error);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorDTO> handleAuthentication(AuthenticationException e, HttpServletRequest request) {
        ErrorDTO error = new ErrorDTO(
                "AUTH_REQUIRED",
                401,
                "Full authentication is required to access this resource",
                Instant.now(),
                HtmlUtils.htmlEscape(request.getRequestURI())
        );
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(error);
    }

    @ExceptionHandler({InternalAuthenticationServiceException.class,
                    BadCredentialsException.class})
    public ResponseEntity<ErrorDTO> handleInvalidCredentials(RuntimeException e, HttpServletRequest request) {
        ErrorDTO error = new ErrorDTO(
                "AUTH_MISSING",
                401,
                "Invalid username or password",
                Instant.now(),
                HtmlUtils.htmlEscape(request.getRequestURI())
        );
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDTO> handleException(Exception e, HttpServletRequest request){
        ErrorDTO error = new ErrorDTO(
                "INTERNAL_ERROR",
                500,
                "An unexpected error occurred",
                Instant.now(),
                HtmlUtils.htmlEscape(request.getRequestURI())
        );
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(error);
    }
}
