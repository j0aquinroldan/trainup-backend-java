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
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.util.HtmlUtils;

import java.time.Instant;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceInUseException.class)
    public ResponseEntity<ErrorDTO> handleResourceInUse(ResourceInUseException e, HttpServletRequest request) {
        ErrorDTO error = new ErrorDTO(
                "RESOURCE_IN_USE",
                409,
                e.getMessage(),
                Instant.now(),
                HtmlUtils.htmlEscape(request.getRequestURI())
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler({ResourceNotFoundException.class, NoResourceFoundException.class})
    public ResponseEntity<ErrorDTO> handleResourceNotFoundException(Exception e, HttpServletRequest request){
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

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDTO> handleValidationErrors(MethodArgumentNotValidException e, HttpServletRequest request) {

        String errors = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(er -> er.getField() + ": " + er.getDefaultMessage())
                .collect(Collectors.joining(", "));

        ErrorDTO error = new ErrorDTO(
                "BAD_REQUEST",
                400,
                errors,
                Instant.now(),
                HtmlUtils.htmlEscape(request.getRequestURI())
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorDTO> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e, HttpServletRequest request){
        ErrorDTO error = new ErrorDTO(
                "BAD_REQUEST",
                400,
                "Error on param '" + e.getName() + "'. Type mismatch",
                Instant.now(),
                HtmlUtils.htmlEscape(request.getRequestURI())
        );
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(error);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorDTO> handleMethodArgumentTypeMismatchException(HttpRequestMethodNotSupportedException e, HttpServletRequest request){
        ErrorDTO error = new ErrorDTO(
                "METHOD_NOT_ALLOWED",
                405,
                e.getMessage(),
                Instant.now(),
                HtmlUtils.htmlEscape(request.getRequestURI())
        );
        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(error);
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
        return unauthorizedResponse("TOKEN_EXPIRED", "Expired token", request);
    }

    @ExceptionHandler({SignatureException.class, MalformedJwtException.class})
    public ResponseEntity<ErrorDTO> handleMalformed(Exception e, HttpServletRequest request) {
        return unauthorizedResponse("TOKEN_INVALID", "The token provided is corrupt or invalid", request);
    }

    @ExceptionHandler({AuthenticationException.class, MissingTokenException.class})
    public ResponseEntity<ErrorDTO> handleAuthentication(Exception  e, HttpServletRequest request) {
        return unauthorizedResponse("UNAUTHENTICATED", "Full authentication is required to access this resource", request);
    }

    @ExceptionHandler({InternalAuthenticationServiceException.class,
                    BadCredentialsException.class})
    public ResponseEntity<ErrorDTO> handleInvalidCredentials(RuntimeException e, HttpServletRequest request) {
        return unauthorizedResponse("INVALID_CREDENTIALS", "Invalid username or password", request);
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

    private ResponseEntity<ErrorDTO> unauthorizedResponse(String error, String msg, HttpServletRequest request){
        ErrorDTO errordto = new ErrorDTO(
                error,
                401,
                msg,
                Instant.now(),
                HtmlUtils.htmlEscape(request.getRequestURI())
        );
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(errordto);
    }
}
