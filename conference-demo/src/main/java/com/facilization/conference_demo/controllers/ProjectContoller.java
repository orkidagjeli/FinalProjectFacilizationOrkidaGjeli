package com.facilization.conference_demo.controllers;


import com.facilization.conference_demo.dto.ProjectRequestDTO;
import com.facilization.conference_demo.dto.ProjectResponseDTO;
import com.facilization.conference_demo.model.Project;
import com.facilization.conference_demo.services.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController  // in Spring Boot is basically a shortcut that turns a class into a web API controller that returns data (not views/pages).
@RequestMapping("/api/projects")
@Tag(name = "Projects", description = "Operations related to project management")
public class ProjectContoller {

    private final ProjectService projectService;

    public ProjectContoller(ProjectService projectService) {
        this.projectService = projectService;
    }

    // CREATE PROJECT
    @Operation(
            summary = "Create a new project",
            description = "Creates a project for a specific user by userId"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Project created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PostMapping
    public ProjectResponseDTO createProject(
            @RequestParam Long userId,
            @Valid @RequestBody ProjectRequestDTO dto) {

        return projectService.createProject(userId, dto);
    }

    // GET PROJECT BY ID
    @Operation(
            summary = "Get project by ID",
            description = "Fetch a single project using its unique ID"
    )
    @GetMapping("/{id}")
    public ProjectResponseDTO getProjectById(@PathVariable Long id) {

        return projectService.getProjectById(id);
    }

    // GET ALL PROJECTS (PAGINATION)
    @Operation(
            summary = "Get all projects (paginated)",
            description = "Returns a paginated list of all projects"
    )
    @GetMapping
    public Page<ProjectResponseDTO> getAllProjects(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return projectService.getAllProjects(PageRequest.of(page, size));
    }

    // UPDATE PROJECT
    @Operation(
            summary = "Update project",
            description = "Updates project details by ID"
    )
    @PutMapping("/{id}")
    public ProjectResponseDTO updateProject(
            @PathVariable Long id,
            @Valid @RequestBody ProjectRequestDTO dto) {

        return projectService.updateProject(id, dto);
    }

    // DELETE PROJECT
    @Operation(
            summary = "Delete project",
            description = "Deletes a project permanently"
    )
    @DeleteMapping("/{id}")
    public void deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
    }
}
