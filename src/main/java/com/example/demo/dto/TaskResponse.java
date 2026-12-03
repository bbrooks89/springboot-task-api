package com.example.demo.dto;

import com.example.demo.model.Task;

/**
 * What the API returns for a task.
 */
public record TaskResponse(Long id, String title, boolean completed) {

    public static TaskResponse from(Task task) {
        return new TaskResponse(task.getId(), task.getTitle(), task.isCompleted());
    }
}
