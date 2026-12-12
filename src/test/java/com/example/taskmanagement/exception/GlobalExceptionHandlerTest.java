package com.example.taskmanagement.exception;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void databaseConstraintFailureReturnsConflictResponse() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/users/1");

        var response = handler.handleDataIntegrityViolation(request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Operation violates database constraints", response.getBody().get("message"));
        assertEquals("/api/users/1", response.getBody().get("path"));
    }

    @Test
    void nonstandardHttpStatusUsesFallbackErrorName() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/tasks");
        ResponseStatusException exception = new ResponseStatusException(
                HttpStatusCode.valueOf(599),
                "Nonstandard status"
        );

        var response = handler.handleResponseStatusException(exception, request);

        assertEquals(599, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("HTTP Error", response.getBody().get("error"));
        assertEquals("Nonstandard status", response.getBody().get("message"));
    }

    @Test
    void validationFailureReturnsBadRequestAndFieldErrors() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/users");
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(
                new FieldError("userRequestDTO", "name", "Name is required"),
                new FieldError("userRequestDTO", "email", "Enter a valid email address")
        ));
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        when(exception.getBindingResult()).thenReturn(bindingResult);

        var response = handler.handleValidationException(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Validation failed", response.getBody().get("message"));
        assertEquals(Map.of("name", "Name is required", "email", "Enter a valid email address"),
                response.getBody().get("errors"));
        assertEquals("/api/users", response.getBody().get("path"));
    }

    @Test
    void typeMismatchUsesParameterNameInBadRequestMessage() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/users/not-a-number");
        MethodArgumentTypeMismatchException exception = mock(MethodArgumentTypeMismatchException.class);
        when(exception.getName()).thenReturn("id");

        var response = handler.handleTypeMismatch(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid value for parameter: id", response.getBody().get("message"));
        assertEquals("/api/users/not-a-number", response.getBody().get("path"));
    }

    @Test
    void invalidTaskStatusReturnsStatusSpecificBadRequestMessage() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/tasks/status/UNKNOWN");
        MethodArgumentTypeMismatchException exception = mock(MethodArgumentTypeMismatchException.class);
        when(exception.getName()).thenReturn("status");

        var response = handler.handleTypeMismatch(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Status must be PENDING, IN_PROGRESS or COMPLETED", response.getBody().get("message"));
    }

    @Test
    void unreadableRequestBodyReturnsBadRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/tasks");

        var response = handler.handleInvalidJson(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid JSON format or incorrect field value", response.getBody().get("message"));
        assertEquals("/api/tasks", response.getBody().get("path"));
    }
}
