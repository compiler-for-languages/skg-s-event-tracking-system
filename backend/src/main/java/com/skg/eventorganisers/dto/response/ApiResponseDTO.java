package com.skg.eventorganisers.dto.response;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Uniform envelope for acknowledgement and error responses so that every
 * client (web UI, Swagger, Postman) observes the same contract.
 */
public class ApiResponseDTO {

    private LocalDateTime timestamp;
    private int status;
    private String message;
    private Map<String, String> errors;

    public ApiResponseDTO() {
    }

    public ApiResponseDTO(int status, String message) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.message = message;
    }

    public ApiResponseDTO(int status, String message, Map<String, String> errors) {
        this(status, message);
        this.errors = errors;
    }

    public static ApiResponseDTO of(int status, String message) {
        return new ApiResponseDTO(status, message);
    }

    public static ApiResponseDTO withErrors(int status, String message, Map<String, String> errors) {
        return new ApiResponseDTO(status, message, errors);
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Map<String, String> getErrors() {
        return errors;
    }

    public void setErrors(Map<String, String> errors) {
        this.errors = errors;
    }
}
