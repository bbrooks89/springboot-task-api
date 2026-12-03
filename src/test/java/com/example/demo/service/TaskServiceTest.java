package com.example.demo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.dto.TaskRequest;
import com.example.demo.exception.TaskNotFoundException;
import com.example.demo.model.Task;
import com.example.demo.repository.TaskRepository;

/** Unit tests: TaskService with a fake (mocked) repository, no Spring, no database. */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository repository;

    @InjectMocks
    private TaskService service;

    @Test
    void createTrimsTitleAndSaves() {
        when(repository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task created = service.create(new TaskRequest("  Write tests  ", false));

        assertThat(created.getTitle()).isEqualTo("Write tests");
        assertThat(created.isCompleted()).isFalse();
        verify(repository).save(any(Task.class));
    }

    @Test
    void createWithoutCompletedDefaultsToFalse() {
        when(repository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task created = service.create(new TaskRequest("No status given", null));

        assertThat(created.isCompleted()).isFalse();
    }

    @Test
    void findAllWithoutFilterReturnsEveryTask() {
        when(repository.findAll()).thenReturn(List.of(new Task("A", false), new Task("B", true)));

        assertThat(service.findAll(null)).hasSize(2);
        verify(repository, never()).findByCompleted(anyBoolean());
    }

    @Test
    void findAllWithFilterUsesFindByCompleted() {
        when(repository.findByCompleted(true)).thenReturn(List.of(new Task("Done", true)));

        assertThat(service.findAll(true)).extracting(Task::getTitle).containsExactly("Done");
        verify(repository, never()).findAll();
    }

    @Test
    void updateChangesTitleAndStatus() {
        Task existing = new Task("Old title", false);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Task updated = service.update(1L, new TaskRequest("New title", true));

        assertThat(updated.getTitle()).isEqualTo("New title");
        assertThat(updated.isCompleted()).isTrue();
    }

    @Test
    void updateMissingTaskThrowsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(99L, new TaskRequest("x", false)))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessage("Task 99 not found");
    }

    @Test
    void deleteMissingTaskThrowsAndDeletesNothing() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(99L)).isInstanceOf(TaskNotFoundException.class);
        verify(repository, never()).deleteById(anyLong());
    }
}
