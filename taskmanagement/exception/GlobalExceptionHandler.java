package com.example.taskmanagement.exception;

// Provides information about the incoming HTTP request.
import jakarta.servlet.http.HttpServletRequest;

// Provides standard HTTP status codes.
import org.springframework.http.HttpStatus;

// Represents an HTTP response with status, headers and body.
import org.springframework.http.ResponseEntity;

// Represents invalid or unreadable JSON request bodies.
import org.springframework.http.converter.HttpMessageNotReadableException;

// Represents DTO validation failures.
import org.springframework.web.bind.MethodArgumentNotValidException;

// Specifies which exception a method should handle.
import org.springframework.web.bind.annotation.ExceptionHandler;

// Enables global exception handling across REST controllers.
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Represents incorrect URL parameter values or data types.
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

// Represents exceptions containing an HTTP status and error message.
import org.springframework.web.server.ResponseStatusException;

// Provides the current UTC date and time.
import java.time.Instant;

// Stores key-value pairs while maintaining insertion order.
import java.util.LinkedHashMap;

// Provides the interface for storing key-value pairs.
import java.util.Map;

@RestControllerAdvice
// Handles exceptions from all REST controllers globally.
public class GlobalExceptionHandler {

    // 1. Handle User/Task Not Found and Conflict

    // Executes this method whenever ResponseStatusException occurs.
    @ExceptionHandler(ResponseStatusException.class)

    // Returns an HTTP response containing error information as key-value pairs.
    public ResponseEntity<Map<String, Object>> handleResponseStatusException(
            ResponseStatusException ex, // Contains exception details.
            HttpServletRequest request) { // Contains incoming request details.

        // Creates a structured error response using the common method.
        Map<String, Object> response = createErrorResponse(
                ex.getStatusCode().value(), // Extracts the numerical HTTP status code.
                ex.getReason(), // Extracts the exception's error message.
                request.getRequestURI() // Extracts the requested API path.
        );

        // Returns the HTTP response to the client.
        return ResponseEntity
                .status(ex.getStatusCode()) // Sets the HTTP status from the exception.
                .body(response); // Adds the error map to the response body.
    }

    // 2. Handle Validation Errors

    // Executes this method when DTO validation triggered by @Valid fails.
    @ExceptionHandler(MethodArgumentNotValidException.class)

    // Returns an HTTP response containing validation error details.
    public ResponseEntity<Map<String, Object>> handleValidationException(
            MethodArgumentNotValidException ex, // Contains validation failure details.
            HttpServletRequest request) { // Contains incoming request details.

        // Creates a map to store invalid field names and their error messages.
        Map<String, String> errors = new LinkedHashMap<>();

        // Retrieves all field validation errors and iterates through them.
        ex.getBindingResult().getFieldErrors().forEach(error ->

                // Stores an error only if that field does not already have a message.
                errors.putIfAbsent(
                        error.getField(), // Retrieves the invalid field name.
                        error.getDefaultMessage() // Retrieves the validation error message.
                )
        );

        // Creates the common error response.
        Map<String, Object> response = createErrorResponse(
                400, // Specifies the Bad Request status code.
                "Validation failed", // Specifies the general error message.
                request.getRequestURI() // Retrieves the requested API path.
        );

        // Adds individual field validation errors to the response map.
        response.put("errors", errors);

        // Returns HTTP 400 Bad Request along with the error response.
        return ResponseEntity.badRequest().body(response);
    }

    // 3. Handle Invalid URL Parameters

    // Executes this method when a URL parameter cannot be converted to its expected type.
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)

    // Returns an HTTP response containing invalid parameter details.
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, // Contains parameter mismatch details.
            HttpServletRequest request) { // Contains incoming request details.

        // Creates an error message for the invalid parameter.
        String message = "Invalid value for parameter: "
                + ex.getName(); // Retrieves the invalid parameter name.

        // Checks whether the invalid parameter is task status.
        if ("status".equals(ex.getName())) {

            // Replaces the general message with the allowed task statuses.
            message = "Status must be PENDING, "
                    + "IN_PROGRESS or COMPLETED";
        }

        // Creates the common error response.
        Map<String, Object> response = createErrorResponse(
                400, // Specifies the Bad Request status code.
                message, // Provides the appropriate error message.
                request.getRequestURI() // Retrieves the requested API path.
        );

        // Returns HTTP 400 Bad Request along with the error response.
        return ResponseEntity.badRequest().body(response);
    }

    // 4. Handle Invalid JSON

    // Executes this method when the JSON request body cannot be read or converted.
    @ExceptionHandler(HttpMessageNotReadableException.class)

    // Returns an HTTP response containing JSON error details.
    public ResponseEntity<Map<String, Object>> handleInvalidJson(
            HttpMessageNotReadableException ex, // Contains JSON conversion error details.
            HttpServletRequest request) { // Contains incoming request details.

        // Creates the common error response for invalid JSON.
        Map<String, Object> response = createErrorResponse(
                400, // Specifies the Bad Request status code.
                "Invalid JSON format or incorrect field value", // Explains the error.
                request.getRequestURI() // Retrieves the requested API path.
        );

        // Returns HTTP 400 Bad Request along with the error response.
        return ResponseEntity.badRequest().body(response);
    }

    // Common method to create error responses

    // Reusable method that creates a consistent error response for all exceptions.
    private Map<String, Object> createErrorResponse(
            int status, // Receives the numerical HTTP status code.
            String message, // Receives the error message.
            String path) { // Receives the requested API path.

        // Creates a map that maintains the insertion order of response fields.
        Map<String, Object> response = new LinkedHashMap<>();

        // Converts the numerical status code into an HttpStatus enum, or null if unknown.
        HttpStatus httpStatus = HttpStatus.resolve(status);

        // Adds the current UTC timestamp as a String.
        response.put("timestamp", Instant.now().toString());

        // Adds the numerical HTTP status code.
        response.put("status", status);

        // Checks whether the HTTP status was successfully resolved.
        response.put("error", httpStatus != null
                ? httpStatus.getReasonPhrase() // Adds the standard HTTP status description.
                : "HTTP Error"); // Adds a default description for an unknown status.

        // Adds the specific error message.
        response.put("message", message);

        // Adds the API endpoint where the error occurred.
        response.put("path", path);

        // Returns the completed error response map.
        return response;
    }
}