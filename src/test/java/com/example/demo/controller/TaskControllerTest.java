package com.example.demo.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.dto.TaskRequest;
import com.example.demo.exception.TaskNotFoundException;
import com.example.demo.model.Task;
import com.example.demo.service.TaskService;

/** Web-layer tests: real HTTP handling, JSON and error handling; the service is mocked. */
@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService service;

    private static Task task(long id, String title, boolean completed) {
        Task task = new Task(title, completed);
        task.setId(id);
        return task;
    }

    @Test
    void listReturnsTasks() throws Exception {
        when(service.findAll(null)).thenReturn(List.of(task(1, "Write tests", false)));

        mockMvc.perform(get("/api/v1/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Write tests"))
                .andExpect(jsonPath("$[0].completed").value(false));
    }

    @Test
    void listPassesCompletedFilter() throws Exception {
        when(service.findAll(true)).thenReturn(List.of(task(2, "Done", true)));

        mockMvc.perform(get("/api/v1/tasks").param("completed", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Done"));
    }

    @Test
    void createReturns201WithLocationHeader() throws Exception {
        when(service.create(any(TaskRequest.class))).thenReturn(task(5, "New task", false));

        mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "New task", "completed": false}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/tasks/5"))
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    void createWithBlankTitleReturns400AndNeverCallsService() throws Exception {
        mockMvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "   ", "completed": false}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid request"))
                .andExpect(jsonPath("$.errors.title").value("title is required"));

        verifyNoInteractions(service);
    }

    @Test
    void getMissingTaskReturns404ProblemDetail() throws Exception {
        when(service.findById(99L)).thenThrow(new TaskNotFoundException(99L));

        mockMvc.perform(get("/api/v1/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Task 99 not found"));
    }

    @Test
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/api/v1/tasks/1"))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }
}
