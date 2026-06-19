package com.facilization.conference_demo.integrationTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.facilization.conference_demo.dto.UserRequestDTO;
import com.facilization.conference_demo.model.Users;
import com.facilization.conference_demo.repositories.UserRepository;

import jakarta.transaction.Transactional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
@AutoConfigureMockMvc(addFilters = false)
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    // -------------------------
    // CREATE USER
    // -------------------------
    @Test
    void createUser_shouldReturn200_andUserCreated() throws Exception {

        UserRequestDTO request = new UserRequestDTO();
        request.setUsername("john");
        request.setEmail("john@test.com");
        request.setPassword("12345678");

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("john"))
                .andExpect(jsonPath("$.email").value("john@test.com"));
    }

    // -------------------------
    // GET USER BY ID
    // -------------------------
    @Test
    void getUserById_shouldReturnUser() throws Exception {

        Users user = new Users();
        user.setUsername("alice");
        user.setEmail("alice@test.com");
        user.setPassword("12345678");

        Users saved = userRepository.save(user);

        mockMvc.perform(get("/api/users/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("alice"))
                .andExpect(jsonPath("$.email").value("alice@test.com"));
    }

    // -------------------------
    // DELETE USER
    // -------------------------
    @Test
    void deleteUser_shouldReturn200() throws Exception {

        Users user = new Users();
        user.setUsername("bob");
        user.setEmail("bob@test.com");
        user.setPassword("12345678");

        Users saved = userRepository.save(user);

        mockMvc.perform(delete("/api/users/" + saved.getId()))
                .andExpect(status().isOk());
                 assertThat(userRepository.findById(saved.getId())).isEmpty();
    }

}