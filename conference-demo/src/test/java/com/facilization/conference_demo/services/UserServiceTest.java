package com.facilization.conference_demo.services;

import com.facilization.conference_demo.dto.UserRequestDTO;
import com.facilization.conference_demo.model.Users;
import com.facilization.conference_demo.repositories.UserRepository;
import com.facilization.conference_demo.exception.ResourceNotFoundException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void createUser_shouldReturnSavedUser() {

        UserRequestDTO dto = new UserRequestDTO();
        dto.setUsername("john");
        dto.setEmail("john@test.com");
        dto.setPassword("12345678");

        Users savedUser = new Users();
        savedUser.setId(1L);
        savedUser.setUsername(dto.getUsername());
        savedUser.setEmail(dto.getEmail());

        when(userRepository.save(any(Users.class))).thenReturn(savedUser);

        var result = userService.createUser(dto);

        assertNotNull(result);
        assertEquals("john", result.getUsername());
        assertEquals("john@test.com", result.getEmail());

        verify(userRepository, times(1)).save(any(Users.class));
    }

    @Test
    void getUserById_shouldReturnUser_whenUserExists() {

        Users user = new Users();
        user.setId(1L);
        user.setUsername("john");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        var result = userService.getUserById(1L);

        assertEquals(1L, result.getId());
        assertEquals("john", result.getUsername());
    }

    @Test
    void getUserById_shouldThrowException_whenUserNotFound() {

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> userService.getUserById(1L));
    }

    @Test
    void getAllUsers_shouldReturnPagedUsers() {

        Users user = new Users();
        user.setId(1L);
        user.setUsername("john");

        Page<Users> page = new PageImpl<>(List.of(user));

        when(userRepository.findAll(any(PageRequest.class))).thenReturn(page);

        Page<?> result = userService.getAllUsers(PageRequest.of(0, 10));

        assertEquals(1, result.getTotalElements());
    }

    @Test
    void deleteUser_shouldCallRepository() {

        Users user = new Users();
        user.setId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        doNothing().when(userRepository).delete(user);

        userService.deleteUser(1L);

        verify(userRepository, times(1)).delete(user);
    }
}