package com.facilization.conference_demo.controllers;

import com.facilization.conference_demo.dto.RegisterRequest;
import com.facilization.conference_demo.services.AuthService;
import com.facilization.conference_demo.services.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.facilization.conference_demo.dto.UserResponseDTO;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    // ✅ ADD THIS
    @GetMapping("/test")
    public String test() {
        return "Authenticated successfully!";
    }

    @GetMapping("/me")
    public UserResponseDTO getCurrentUser(Authentication authentication) {

        String email = authentication.getName();

        return userService.getUserByEmail(email);
    }

}