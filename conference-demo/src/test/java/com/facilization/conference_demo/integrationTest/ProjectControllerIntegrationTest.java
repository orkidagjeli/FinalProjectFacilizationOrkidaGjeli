package com.facilization.conference_demo.integrationTest;

import com.facilization.conference_demo.dto.ProjectRequestDTO;
import com.facilization.conference_demo.model.Users;
import com.facilization.conference_demo.repositories.ProjectRepository;
import com.facilization.conference_demo.repositories.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional // everything created during the test is a rollback
@AutoConfigureMockMvc(addFilters = false) // creates a MacMvc obj so you can simulate HTTP requests
public class ProjectControllerIntegrationTest {
    @Autowired
        private MockMvc mockMvc;  //Used to send fake HTTP requests.

        @Autowired
        private ObjectMapper objectMapper;  //Converts Java objects into JSON.

        @Autowired
        private UserRepository userRepository;  //Used to create test data.

        @Autowired
        private ProjectRepository projectRepository;  //Available if you want to verify the project was actually saved.

        @Test
        void createProject_shouldReturn200() throws Exception {

            // ARRANGE
            Users user = new Users();
            user.setUsername("john");
            user.setEmail("john@test.com");
            user.setPassword("123456788");
            user = userRepository.save(user);

            ProjectRequestDTO request = new ProjectRequestDTO();
            request.setName("Test Project");
            request.setDescription("Test Desc");

            // ACT + ASSERT
            mockMvc.perform(
                            post("/api/projects")  // simulate the post /api/projects
                                    .param("userId", user.getId().toString()) // adds api/projects?userId=1
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(request))
                    )
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("Test Project"))
                    .andExpect(jsonPath("$.ownerUsername").value("john"));
        }
    }

