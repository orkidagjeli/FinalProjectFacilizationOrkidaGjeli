package com.facilization.conference_demo.services;

import com.facilization.conference_demo.dto.ProjectRequestDTO;
import com.facilization.conference_demo.dto.ProjectResponseDTO;
import com.facilization.conference_demo.exception.ResourceNotFoundException;
import com.facilization.conference_demo.model.Project;
import com.facilization.conference_demo.model.Users;
import com.facilization.conference_demo.repositories.ProjectRepository;
import com.facilization.conference_demo.repositories.UserRepository;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectService(ProjectRepository projectRepository,
                          UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }
  // we will need this method to map the entities to DTO
    private ProjectResponseDTO mapToDTO(Project project) {

        ProjectResponseDTO dto = new ProjectResponseDTO();

        dto.setId(project.getId());
        dto.setName(project.getName());
        dto.setDescription(project.getDescription());

        if (project.getOwner() != null) {
            dto.setOwnerId(project.getOwner().getId());
            dto.setOwnerUsername(project.getOwner().getUsername());
        }

        dto.setCreatedAt(project.getCreatedAt());

        return dto;
    }

    // CREATE project
    public ProjectResponseDTO createProject(Long userId, ProjectRequestDTO dto) {

        Users owner = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Project project = new Project();
        project.setName(dto.getName());
        project.setDescription(dto.getDescription());
        project.setOwner(owner);

        Project saved = projectRepository.save(project);

        return mapToDTO(saved);
    }

    // GET by ID
    public ProjectResponseDTO getProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        return mapToDTO(project);
    }

    // GET all
    public Page<ProjectResponseDTO> getAllProjects(Pageable pageable) {

        return projectRepository.findAll(pageable)
                .map(project -> {
                    ProjectResponseDTO dto = new ProjectResponseDTO();

                    dto.setId(project.getId());
                    dto.setName(project.getName());
                    dto.setDescription(project.getDescription());
                    dto.setCreatedAt(project.getCreatedAt());

                    if (project.getOwner() != null) {
                        dto.setOwnerId(project.getOwner().getId());
                        dto.setOwnerUsername(project.getOwner().getUsername());
                    }

                    return dto;
                });
    }

    // UPDATE
    public ProjectResponseDTO updateProject(Long id, ProjectRequestDTO dto) {

        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        project.setName(dto.getName());
        project.setDescription(dto.getDescription());

        Project saved = projectRepository.save(project);

        return mapToDTO(saved);
    }

    // DELETE
    public void deleteProject(Long id) {

        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        projectRepository.delete(project);
    }
}