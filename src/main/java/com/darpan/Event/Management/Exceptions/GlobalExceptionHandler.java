package com.darpan.Event.Management.Exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler extends RuntimeException {

    @ExceptionHandler(InvalidEventException.class)
    public ResponseEntity<?> handleInvalidEvent(InvalidEventException ex) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(FutureEventTimeException.class)
    public ResponseEntity<?> handleFutureTime(FutureEventTimeException ex) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

//    // Fallback for any unhandled exception
//    @ExceptionHandler(Exception.class)
//    public ResponseEntity<?> handleGeneric(Exception ex) {
//        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong.");
//    }


    private ResponseEntity<Map<String, Object>> buildError(HttpStatus status, String message) {

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);

        return new ResponseEntity<>(body, status);
    }
}
