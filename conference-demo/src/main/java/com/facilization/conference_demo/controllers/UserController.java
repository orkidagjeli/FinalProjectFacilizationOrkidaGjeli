package com.facilization.conference_demo.controllers;

import com.facilization.conference_demo.dto.UserRequestDTO;
import com.facilization.conference_demo.dto.UserResponseDTO;
import com.facilization.conference_demo.model.Users;
import com.facilization.conference_demo.services.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "User management operations")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // POST /api/users
    @PostMapping
    public UserResponseDTO createUser(
            @Valid @RequestBody UserRequestDTO dto) {

        return userService.createUser(dto);
    }

    // GET /api/users/{id}
    @GetMapping("/{id}")
    public UserResponseDTO getUserById(@PathVariable Long id) {

        return userService.getUserById(id);
    }

    // GET /api/users?page=0&size=10
    @GetMapping
    public Page<UserResponseDTO> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return userService.getAllUsers(PageRequest.of(page, size));
    }
    // delete users
    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {

        userService.deleteUser(id);
    }

    @GetMapping("/me")
    public UserResponseDTO getCurrentUser(Authentication authentication) {

        String email = authentication.getName();

        return userService.getUserByEmail(email);
    }
}
