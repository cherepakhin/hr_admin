package ru.perm.v.hradmin.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ErrorResponseTest {

    @Test
    void constructorSetsAllFields() {
        LocalDateTime now = LocalDateTime.now();
        ErrorResponse error = new ErrorResponse(404, "Not found", now);

        assertEquals(404, error.getStatus());
        assertEquals("Not found", error.getMessage());
        assertEquals(now, error.getTimestamp());
    }

    @Test
    void setStatusUpdatesValue() {
        ErrorResponse error = new ErrorResponse(200, "OK", LocalDateTime.now());
        error.setStatus(500);
        assertEquals(500, error.getStatus());
    }

    @Test
    void setMessageUpdatesValue() {
        ErrorResponse error = new ErrorResponse(200, "OK", LocalDateTime.now());
        error.setMessage("Error");
        assertEquals("Error", error.getMessage());
    }

    @Test
    void setTimestampUpdatesValue() {
        LocalDateTime newTime = LocalDateTime.now();
        ErrorResponse error = new ErrorResponse(200, "OK", LocalDateTime.now());
        error.setTimestamp(newTime);
        assertEquals(newTime, error.getTimestamp());
    }

    @Test
    void differentStatusCodes() {

        assertEquals(400, new ErrorResponse(400, "Bad request", LocalDateTime.now()).getStatus());
        assertEquals(409, new ErrorResponse(409, "Conflict", LocalDateTime.now()).getStatus());
        assertEquals(500, new ErrorResponse(500, "Server error", LocalDateTime.now()).getStatus());
    }
}
