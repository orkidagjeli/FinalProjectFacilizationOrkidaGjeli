package com.facilization.conference_demo.services;

import com.facilization.conference_demo.dto.TaskRequestDTO;
import com.facilization.conference_demo.dto.TaskResponseDTO;
import com.facilization.conference_demo.enums.Priority;
import com.facilization.conference_demo.enums.TaskStatus;
import com.facilization.conference_demo.exception.ResourceNotFoundException;
import com.facilization.conference_demo.model.Project;
import com.facilization.conference_demo.model.Task;
import com.facilization.conference_demo.model.Users;
import com.facilization.conference_demo.repositories.ProjectRepository;
import com.facilization.conference_demo.repositories.TaskRepository;
import com.facilization.conference_demo.repositories.UserRepository;
import com.facilization.conference_demo.services.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskService taskService;

    private Users user;
    private Project project;
    private Task task;

    @Mock
    private EmailService emailService; // ✅ THIS FIXES YOUR ERROR

    @BeforeEach
    void setUp() {

        user = new Users();
        user.setId(1L);
        user.setUsername("john");

        project = new Project();
        project.setId(1L);
        project.setName("Test Project");
        project.setOwner(user);

        task = new Task();
        task.setId(1L);
        task.setTitle("Task 1");
        task.setStatus(TaskStatus.TODO);
    }

    // ---------------- CREATE TASK ----------------
    @Test
    void createTask_shouldReturnTask() {

        TaskRequestDTO request = new TaskRequestDTO();
        request.setTitle("Task 1");
        request.setDescription("Test description");
        request.setStatus(TaskStatus.TODO);
        request.setPriority(Priority.MEDIUM);

        when(projectRepository.findById(1L))
                .thenReturn(Optional.of(project));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(i -> i.getArgument(0));

        TaskResponseDTO result =
                taskService.createTask(1L, 1L, request);

        assertNotNull(result);
        assertEquals("Task 1", result.getTitle());

        verify(taskRepository, times(1)).save(any(Task.class));
    }

    // ---------------- GET BY ID ----------------
    @Test
    void getTaskById_shouldReturnTask() {

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        TaskResponseDTO result = taskService.getTaskById(1L);

        assertEquals("Task 1", result.getTitle());
    }

    // ---------------- UPDATE ----------------
    @Test
    void updateTask_shouldUpdateTask() {

        TaskRequestDTO updated = new TaskRequestDTO();
        updated.setTitle("Updated Task");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        TaskResponseDTO result = taskService.updateTask(1L, updated);

        assertEquals("Updated Task", result.getTitle());

        verify(taskRepository).save(task);
    }

    // ---------------- DELETE ----------------
    @Test
    void deleteTask_shouldCallRepository() {

        Task task = new Task();
        task.setId(1L);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task)); // ✅ REQUIRED

        doNothing().when(taskRepository).delete(task);

        taskService.deleteTask(1L);

        verify(taskRepository).delete(task);
    }

    // ---------------- EXCEPTION TEST ----------------
    @Test
    void getTaskById_shouldThrowException_whenNotFound() {

        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> taskService.getTaskById(1L));
    }
}