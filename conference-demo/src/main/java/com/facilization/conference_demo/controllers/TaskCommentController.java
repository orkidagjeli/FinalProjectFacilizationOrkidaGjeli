package com.facilization.conference_demo.controllers;

import com.facilization.conference_demo.dto.TaskCommentRequestDTO;
import com.facilization.conference_demo.dto.TaskCommentResponseDTO;
import com.facilization.conference_demo.services.TaskCommentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskCommentController {

    private final TaskCommentService commentService;

    public TaskCommentController(TaskCommentService commentService) {
        this.commentService = commentService;
    }

    // ADD COMMENT
    @PostMapping("/{taskId}/comments")
    public TaskCommentResponseDTO addComment(
            @PathVariable Long taskId,
            @RequestBody TaskCommentRequestDTO dto) {

        dto.setTaskId(taskId);
        return commentService.addComment(dto);
    }

    // GET COMMENTS
    @GetMapping("/{taskId}/comments")
    public List<TaskCommentResponseDTO> getComments(@PathVariable Long taskId) {
        return commentService.getCommentsByTask(taskId);
    }
}