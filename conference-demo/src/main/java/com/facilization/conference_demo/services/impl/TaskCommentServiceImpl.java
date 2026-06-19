package com.facilization.conference_demo.services.impl;

import com.facilization.conference_demo.dto.TaskCommentRequestDTO;
import com.facilization.conference_demo.dto.TaskCommentResponseDTO;
import com.facilization.conference_demo.exception.ResourceNotFoundException;
import com.facilization.conference_demo.model.*;
import com.facilization.conference_demo.repositories.*;
import com.facilization.conference_demo.services.TaskCommentService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskCommentServiceImpl implements TaskCommentService {

    private final TaskCommentRepository commentRepo;
    private final TaskRepository taskRepo;
    private final UserRepository userRepo;

    public TaskCommentServiceImpl(TaskCommentRepository commentRepo,
                                  TaskRepository taskRepo,
                                  UserRepository userRepo) {
        this.commentRepo = commentRepo;
        this.taskRepo = taskRepo;
        this.userRepo = userRepo;
    }

    @Override
    public TaskCommentResponseDTO addComment(TaskCommentRequestDTO dto) {

        Task task = taskRepo.findById(dto.getTaskId())
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + dto.getTaskId()));

        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        Users user = userRepo.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        TaskComment comment = new TaskComment();
        comment.setText(dto.getText());
        comment.setTask(task);
        comment.setUser(user);

        commentRepo.save(comment);

        return mapToDTO(comment);
    }

    @Override
    public List<TaskCommentResponseDTO> getCommentsByTask(Long taskId) {

        return commentRepo.findByTaskId(taskId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private TaskCommentResponseDTO mapToDTO(TaskComment c) {
        TaskCommentResponseDTO dto = new TaskCommentResponseDTO();
        dto.setId(c.getId());
        dto.setText(c.getText());
        dto.setTaskId(c.getTask().getId());
        dto.setUserId(c.getUser().getId());
        dto.setUsername(c.getUser().getUsername());
        dto.setCreatedAt(c.getCreatedAt());
        return dto;
    }
}