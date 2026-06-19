package com.facilization.conference_demo.controllers;


import com.facilization.conference_demo.dto.TaskRequestDTO;
import com.facilization.conference_demo.dto.TaskResponseDTO;
import com.facilization.conference_demo.enums.TaskStatus;
import com.facilization.conference_demo.model.Task;
import com.facilization.conference_demo.services.TaskService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Tasks", description = "Task management operations")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // CREATE TASK
    @PostMapping("/projects/{projectId}/tasks")
    public TaskResponseDTO createTask(
            @PathVariable Long projectId,
            @RequestParam Long userId,
            @Valid  @RequestBody TaskRequestDTO request) {

        return taskService.createTask(projectId, userId, request);
    }

    // GET TASK BY ID
    @GetMapping("/tasks/{id}")
    public TaskResponseDTO getTaskById(@PathVariable Long id) {
        return taskService.getTaskById(id);
    }

    // UPDATE TASK
    @PutMapping("/tasks/{id}")
    public TaskResponseDTO updateTask(
            @PathVariable Long id,
            @Valid  @RequestBody TaskRequestDTO taskRequestDTO) {

        return taskService.updateTask(id, taskRequestDTO);
    }

    // DELETE TASK
    @DeleteMapping("/tasks/{id}")
    public void deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
    }

    // GET TASKS DUE TODAY
    @GetMapping("/tasks/due-today")
    public List<TaskResponseDTO> getTasksDueToday() {
        return taskService.getTaskDueToday();
    }

    // GET TASKS BY USER
    @GetMapping("/users/{userId}/tasks")
    public List<TaskResponseDTO> getTasksByUser(@PathVariable Long userId) {
        return taskService.getTaskByUser(userId);
    }

    // GET ALL TASKS
    @GetMapping("/tasks")
    public List<TaskResponseDTO> getAllTasks() {
        return taskService.getAllTasks();
    }


    //used for search bar
    @GetMapping("/tasks/search")
    public List<TaskResponseDTO> searchTasks(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            Authentication authentication
    ) {
        String username = authentication.getName();
        return taskService.searchTasks(query, status, priority, username);
    }

    @GetMapping("/projects/{projectId}/tasks")
    public Page<TaskResponseDTO> getProjectTasks(
            @PathVariable Long projectId,
            @RequestParam(required = false) TaskStatus status,
            @PageableDefault(size = 10) Pageable pageable) {

        return taskService.getProjectTasks(projectId, status, pageable);
    }
}