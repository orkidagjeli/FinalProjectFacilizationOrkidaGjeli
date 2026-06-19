package com.facilization.conference_demo.services;

import com.facilization.conference_demo.dto.TaskCommentRequestDTO;
import com.facilization.conference_demo.dto.TaskCommentResponseDTO;

import java.util.List;

public interface TaskCommentService {

    TaskCommentResponseDTO addComment(TaskCommentRequestDTO dto);

    List<TaskCommentResponseDTO> getCommentsByTask(Long taskId);
}