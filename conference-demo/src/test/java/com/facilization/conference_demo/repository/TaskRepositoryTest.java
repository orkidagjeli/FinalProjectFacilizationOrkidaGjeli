package com.facilization.conference_demo.repository;

import com.facilization.conference_demo.enums.Priority;
import com.facilization.conference_demo.enums.TaskStatus;
import com.facilization.conference_demo.model.Task;
import com.facilization.conference_demo.repositories.TaskRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@Transactional
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setup() {
        taskRepository.deleteAll();
    }

    @Test
    @DisplayName("Should save task successfully")
    void shouldSaveTask() {

        Task task = new Task();
        task.setTitle("Finish Project");
        task.setDescription("Complete repository tests");
        task.setStatus(TaskStatus.TODO);
        task.setPriority(Priority.HIGH);
        task.setDueDate(LocalDate.now());

        Task savedTask = taskRepository.save(task);

        assertNotNull(savedTask.getId());
        assertEquals("Finish Project", savedTask.getTitle());
    }

    @Test
    @DisplayName("Should find task by id")
    void shouldFindTaskById() {

        Task task = new Task();
        task.setTitle("Find Me");
        task.setStatus(TaskStatus.TODO);
        task.setPriority(Priority.MEDIUM);

        Task savedTask = taskRepository.save(task);

        Optional<Task> foundTask =
                taskRepository.findById(savedTask.getId());

        assertTrue(foundTask.isPresent());
        assertEquals("Find Me", foundTask.get().getTitle());
    }

    @Test
    void shouldFindTasksByDueDate() {

        LocalDate today = LocalDate.now();

        Task task = new Task();
        task.setTitle("Due Today");
        task.setStatus(TaskStatus.TODO);
        task.setPriority(Priority.HIGH);
        task.setDueDate(today);

        taskRepository.saveAndFlush(task);

        List<Task> tasks = taskRepository.findByDueDate(today);

        assertEquals(1, tasks.size());
    }

    @Test
    @DisplayName("Should delete task")
    void shouldDeleteTask() {

        Task task = new Task();
        task.setTitle("Delete Me");
        task.setStatus(TaskStatus.TODO);
        task.setPriority(Priority.LOW);

        Task savedTask = taskRepository.save(task);

        taskRepository.delete(savedTask);

        Optional<Task> foundTask =
                taskRepository.findById(savedTask.getId());

        assertFalse(foundTask.isPresent());
    }
}