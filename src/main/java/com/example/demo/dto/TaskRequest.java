package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * What a client sends to create or update a task.
 * Keeps the database entity (and its id) out of the API contract.
 * completed is optional; when it is left out it is treated as false.
 */
public record TaskRequest(
        @NotBlank(message = "title is required")
        @Size(max = 200, message = "title must be 200 characters or fewer")
        String title,
        Boolean completed) {

    public boolean isCompleted() {
        return Boolean.TRUE.equals(completed);
    }
}
