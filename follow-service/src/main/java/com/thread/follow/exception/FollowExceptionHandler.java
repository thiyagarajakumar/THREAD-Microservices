package com.thread.follow.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class FollowExceptionHandler {

    // 400 - Bad Request
    @ExceptionHandler(SelfFollowException.class)
    public ResponseEntity<ErrorResponse> handleSelfFollow(
            SelfFollowException ex) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }

    // 409 - Conflict
    @ExceptionHandler(FollowAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleAlreadyExists(
            FollowAlreadyExistsException ex) {

        return buildResponse(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
    }

    // 404 - Not Found
    @ExceptionHandler(FollowNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            FollowNotFoundException ex) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
    }

    // 500 - Internal Server Error
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(
            Exception ex) {

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Something went wrong"
        );
    }

    // Common response builder
    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String message) {

        ErrorResponse response = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message
        );

        return ResponseEntity
                .status(status)
                .body(response);
            }
            @ExceptionHandler(
            jakarta.validation.ConstraintViolationException.class
        )
        public ResponseEntity<ErrorResponse> handleValidation(
                jakarta.validation.ConstraintViolationException ex) {

            return buildResponse(
                    HttpStatus.BAD_REQUEST,
                    "Invalid user ID"
            );
        }
        
}