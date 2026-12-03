package com.example.demo.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.example.demo.model.Task;

/** Database tests: runs the real query against an in-memory H2 database. */
@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    private TaskRepository repository;

    @Test
    void findByCompletedReturnsOnlyMatchingTasks() {
        repository.save(new Task("Done task", true));
        repository.save(new Task("Open task", false));

        assertThat(repository.findByCompleted(true))
                .extracting(Task::getTitle)
                .containsExactly("Done task");
    }
}
