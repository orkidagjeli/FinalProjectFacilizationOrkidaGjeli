package com.facilization.conference_demo.repository;

import com.facilization.conference_demo.model.Project;
import com.facilization.conference_demo.model.Users;
import com.facilization.conference_demo.repositories.ProjectRepository;
import com.facilization.conference_demo.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ProjectRepositoryTest {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldSaveProject() {

        // Arrange
        Users user = new Users();
        user.setUsername("john");
        user.setEmail("john@test.com");
        user.setPassword("password");

        Users savedUser = userRepository.save(user);

        Project project = new Project();
        project.setName("Conference App");
        project.setDescription("Spring Boot Project");
        project.setOwner(savedUser);

        // Act
        Project savedProject = projectRepository.save(project);

        // Assert
        assertThat(savedProject.getId()).isNotNull();
        assertThat(savedProject.getName()).isEqualTo("Conference App");
        assertThat(savedProject.getOwner().getUsername()).isEqualTo("john");
    }
    @Test
    void shouldDeleteProject() {

        // Arrange
        Users user = new Users();
        user.setUsername("john");
        user.setEmail("john@test.com");
        user.setPassword("password");

        Users savedUser = userRepository.save(user);

        Project project = new Project();
        project.setName("Conference App");
        project.setDescription("Spring Boot Project");
        project.setOwner(savedUser);

        Project savedProject = projectRepository.save(project);

        // Act
        projectRepository.delete(savedProject);

        // Assert
        boolean exists =
                projectRepository.findById(savedProject.getId()).isPresent();

        assertThat(exists).isFalse();
    }

    @Test
    void shouldFindAllProjects() {

        // Arrange
        Users user = new Users();
        user.setUsername("john");
        user.setEmail("john@test.com");
        user.setPassword("password");

        Users savedUser = userRepository.save(user);

        Project project1 = new Project();
        project1.setName("Project One");
        project1.setDescription("Description One");
        project1.setOwner(savedUser);

        Project project2 = new Project();
        project2.setName("Project Two");
        project2.setDescription("Description Two");
        project2.setOwner(savedUser);

        projectRepository.save(project1);
        projectRepository.save(project2);

        // Act
        var projects = projectRepository.findAll();

        // Assert
        assertThat(projects).hasSizeGreaterThanOrEqualTo(2);
    }

}