package com.facilization.conference_demo.services;


import com.facilization.conference_demo.dto.TaskRequestDTO;
import com.facilization.conference_demo.dto.TaskResponseDTO;
import com.facilization.conference_demo.exception.ResourceNotFoundException;
import com.facilization.conference_demo.repositories.TaskRepository;
import com.facilization.conference_demo.specifications.TaskSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.facilization.conference_demo.enums.TaskStatus;
import com.facilization.conference_demo.model.Project;
import com.facilization.conference_demo.model.Task;
import com.facilization.conference_demo.model.Users;
import com.facilization.conference_demo.repositories.ProjectRepository;
import com.facilization.conference_demo.repositories.TaskRepository;
import com.facilization.conference_demo.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public TaskService(TaskRepository taskRepository,
                       ProjectRepository projectRepository,
                       UserRepository userRepository,
                       EmailService emailService
    ) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }


    // Here we create tasks inside a project and assign a user
    public TaskResponseDTO createTask(Long projectId, Long userId, TaskRequestDTO request) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        Users assignee = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        Task task = new Task();

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());

        task.setProject(project);
        task.setAssignee(assignee);

        Task saved = taskRepository.save(task);

        emailService.sendTaskAssignmentEmail(
                assignee.getEmail(),
                saved.getTitle()
        );

        return mapToDTO(saved);
    }

    //Get tas by ID
    public TaskResponseDTO getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        return mapToDTO(task);
    }

    public List<TaskResponseDTO> getAllTasks() {
        return taskRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }
    // update tasks
    public TaskResponseDTO updateTask(Long id, TaskRequestDTO updatedTask) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));

        task.setTitle(updatedTask.getTitle());
        task.setDescription(updatedTask.getDescription());
        task.setStatus(updatedTask.getStatus());
        task.setPriority(updatedTask.getPriority());
        task.setDueDate(updatedTask.getDueDate());

        Task saved = taskRepository.save(task);

        return mapToDTO(saved);
    }

    // DELETE task
    public void deleteTask(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        taskRepository.delete(task);
    }

    //Get task due date
    public List<TaskResponseDTO> getTaskDueToday() {

        LocalDate today = LocalDate.now();

        return taskRepository.findByDueDate(today)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }
    private TaskResponseDTO mapToDTO(Task task) {

        TaskResponseDTO dto = new TaskResponseDTO();

        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setStatus(task.getStatus());
        dto.setPriority(task.getPriority());
        dto.setDueDate(task.getDueDate());
        dto.setCreatedAt(task.getCreatedAt());

        if (task.getProject() != null) {
            dto.setProjectId(task.getProject().getId());
            dto.setProjectName(task.getProject().getName());
        }

        if (task.getAssignee() != null) {
            dto.setAssigneeId(task.getAssignee().getId());
            dto.setAssigneeUsername(task.getAssignee().getUsername());
        }

        return dto;
    }
    //GET tasks assign to a user
    public List<TaskResponseDTO> getTaskByUser(Long userId) {

        System.out.println(" Fetching tasks for userId = " + userId);

        return taskRepository.findTasksByUserId(userId)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    //Get tasks inside a project

    public Page<TaskResponseDTO> getProjectTasks(
            Long projectId,
            TaskStatus status,
            Pageable pageable) {

        Page<Task> tasks;

        if (status != null) {
            tasks = taskRepository.findByProjectIdAndStatus(
                    projectId,
                    status,
                    pageable
            );
        } else {
            tasks = taskRepository.findByProjectId(
                    projectId,
                    pageable
            );
        }

        return tasks.map(this::mapToDTO);
    }

    // search task

    public List<TaskResponseDTO> searchTasks(
            String query,
            String status,
            String priority,
            String userName
    ) {

        Specification<Task> spec = Specification.allOf(
                TaskSpecification.search(query),
                TaskSpecification.hasStatus(status),
                TaskSpecification.hasPriority(priority),
                TaskSpecification.hasUser(userName)
        );
        return taskRepository.findAll(spec)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }
}
