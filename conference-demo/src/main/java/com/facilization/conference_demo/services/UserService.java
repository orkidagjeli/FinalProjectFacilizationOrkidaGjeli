package com.facilization.conference_demo.services;

import com.facilization.conference_demo.dto.UserRequestDTO;
import com.facilization.conference_demo.dto.UserResponseDTO;
import com.facilization.conference_demo.exception.ResourceNotFoundException;
import com.facilization.conference_demo.model.Users;
import com.facilization.conference_demo.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
  // we will need this to map entity to dto
    private UserResponseDTO mapToDTO(Users user) {

        UserResponseDTO dto = new UserResponseDTO();

        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setCreatedAt(user.getCreatedAt());

        return dto;
    }

    // CREATE
    public UserResponseDTO createUser(UserRequestDTO dto) {

        Users user = new Users();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword()); // later we can hash it
        user.setCreatedAt(java.time.LocalDateTime.now());

        Users saved = userRepository.save(user);

        return mapToDTO(saved);
    }

    // GET by ID
    public UserResponseDTO getUserById(Long id) {

        Users user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        return mapToDTO(user);
    }
    // GET all
    public Page<UserResponseDTO> getAllUsers(Pageable pageable) {

        return userRepository.findAll(pageable)
                .map(this::mapToDTO);
    }
    // DELETE
    public void deleteUser(Long id) {

        Users user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        userRepository.delete(user);
    }
    public UserResponseDTO getUserByEmail(String email) {

        Users user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return mapToDTO(user);
    }
}