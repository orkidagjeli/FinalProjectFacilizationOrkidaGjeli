package com.facilization.conference_demo.integrationTest;

import com.facilization.conference_demo.dto.TaskRequestDTO;
import com.facilization.conference_demo.enums.Priority;
import com.facilization.conference_demo.enums.TaskStatus;
import com.facilization.conference_demo.model.Users;
import com.facilization.conference_demo.repositories.TaskRepository;
import com.facilization.conference_demo.repositories.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
@AutoConfigureMockMvc(addFilters = false)
class TaskControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Test
    void createTask_shouldPersistAndReturnResponse() throws Exception {

        // -----------------------
        // ARRANGE (real DB setup)
        // -----------------------
        Users user = new Users();
        user.setUsername("john");
        user.setEmail("john@test.com");
        user.setPassword("password123");
        user = userRepository.save(user);

        TaskRequestDTO request = new TaskRequestDTO();
        request.setTitle("Integration Task");
        request.setDescription("Task created in integration test");
        request.setPriority(Priority.HIGH);
        request.setStatus(TaskStatus.TODO);

        // -----------------------
        // ACT + ASSERT
        // -----------------------
        mockMvc.perform(
                        post("/api/projects/1/tasks")
                                .param("userId", user.getId().toString())
                                .contentType(MediaType.APPLICATION_JSON) // from front we are getting a json
                                .content(objectMapper.writeValueAsString(request)) // converts the java obj to json
                )                                                                  // simulates real front end request
                .andExpect(status().isOk())  //HTTP status
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Integration Task"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.status").value("TODO"));
    }
}