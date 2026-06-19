package com.facilization.conference_demo.services;

import com.facilization.conference_demo.dto.ProjectRequestDTO;
import com.facilization.conference_demo.dto.ProjectResponseDTO;
import com.facilization.conference_demo.model.Project;
import com.facilization.conference_demo.model.Users;
import com.facilization.conference_demo.repositories.ProjectRepository;
import com.facilization.conference_demo.repositories.UserRepository;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

import java.util.Optional;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProjectService projectService;

    @Test
    void createProject_shouldReturnProjectResponseDTO() {

        // ARRANGE
        Long userId = 1L;

        Users user = new Users();
        user.setId(userId);
        user.setUsername("john");

        ProjectRequestDTO request = new ProjectRequestDTO();
        request.setName("Test Project");
        request.setDescription("Test Desc");

        Project savedProject = new Project();
        savedProject.setId(10L);
        savedProject.setName("Test Project");
        savedProject.setDescription("Test Desc");
        savedProject.setOwner(user);

        // MOCK behavior
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(projectRepository.save(any(Project.class))).thenReturn(savedProject);

        // ACT
        ProjectResponseDTO result = projectService.createProject(userId, request);

        // ASSERT
        assertNotNull(result);
        assertEquals("Test Project", result.getName());
        assertEquals("john", result.getOwnerUsername());
        assertEquals(userId, result.getOwnerId());
    }

    @Test
    void getProjectById_shouldReturnProjectResponseDTO_whenProjectExists() {

        // ARRANGE
        Long projectId = 10L;

        Users user = new Users();
        user.setId(1L);
        user.setUsername("john");

        Project project = new Project();
        project.setId(projectId);
        project.setName("Test Project");
        project.setDescription("Test Desc");
        project.setOwner(user);

        // MOCK behavior
        when(projectRepository.findById(projectId))
                .thenReturn(Optional.of(project));

        // ACT
        ProjectResponseDTO result = projectService.getProjectById(projectId);

        // ASSERT
        assertNotNull(result);
        assertEquals(projectId, result.getId());
        assertEquals("Test Project", result.getName());
        assertEquals("Test Desc", result.getDescription());
        assertEquals("john", result.getOwnerUsername());
        assertEquals(1L, result.getOwnerId());
    }

    @Test
    void getProjectById_shouldThrowException_whenProjectNotFound() {

        // ARRANGE
        Long projectId = 99L;

        when(projectRepository.findById(projectId))
                .thenReturn(Optional.empty());

        // ACT + ASSERT
        assertThrows(RuntimeException.class,
                () -> projectService.getProjectById(projectId));
    }
    @Test
    void deleteProject_shouldCallRepositoryDelete_whenProjectExists() {

        Long projectId = 10L;

        Project project = new Project();
        project.setId(projectId);

        when(projectRepository.findById(projectId))
                .thenReturn(Optional.of(project));

        projectService.deleteProject(projectId);

        verify(projectRepository, times(1)).delete(project);
    }

    @Test
    void updateProject_shouldReturnUpdatedProject() {

        Long projectId = 10L;

        Project existingProject = new Project();
        existingProject.setId(projectId);
        existingProject.setName("Old Name");
        existingProject.setDescription("Old Desc");

        ProjectRequestDTO request = new ProjectRequestDTO();
        request.setName("New Name");
        request.setDescription("New Desc");

        Project updatedProject = new Project();
        updatedProject.setId(projectId);
        updatedProject.setName("New Name");
        updatedProject.setDescription("New Desc");

        when(projectRepository.findById(projectId))
                .thenReturn(Optional.of(existingProject));

        when(projectRepository.save(any(Project.class)))
                .thenReturn(updatedProject);

        ProjectResponseDTO result = projectService.updateProject(projectId, request);

        assertEquals("New Name", result.getName());
        assertEquals("New Desc", result.getDescription());
    }


}
