package com.facilization.conference_demo.repositories;

import com.facilization.conference_demo.enums.TaskStatus;
import com.facilization.conference_demo.model.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> , JpaSpecificationExecutor<Task> {
    List<Task> findByDueDate(LocalDate dueDate);

    @Query("SELECT t FROM Task t WHERE t.assignee.id = :userId")
    List<Task> findTasksByUserId(@Param("userId") Long userId);

    @Query(
            value = "SELECT t FROM Task t WHERE t.project.id = :projectId AND t.status = :status",
            countQuery = "SELECT COUNT(t) FROM Task t WHERE t.project.id = :projectId AND t.status = :status"
    )
    Page<Task> findByProjectIdAndStatus(
            @Param("projectId") Long projectId,
            @Param("status") TaskStatus status,
            Pageable pageable
    );

    @Query(
            value = "SELECT t FROM Task t WHERE t.project.id = :projectId",
            countQuery = "SELECT COUNT(t) FROM Task t WHERE t.project.id = :projectId"
    )
    Page<Task> findByProjectId(@Param("projectId") Long projectId, Pageable pageable);


}