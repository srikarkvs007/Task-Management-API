package com.example.taskmanagement.controller;

import com.example.taskmanagement.dto.UserRequestDTO;
import com.example.taskmanagement.dto.UserResponseDTO;
import com.example.taskmanagement.mapper.UserMapper;
import com.example.taskmanagement.model.User;
import com.example.taskmanagement.service.UserDeletionOperations;
import com.example.taskmanagement.service.UserOperations;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserOperations userService;
    private final UserDeletionOperations userDeletionOperations;

    public UserController(
            UserOperations userService,
            UserDeletionOperations userDeletionOperations) {

        this.userService = userService;
        this.userDeletionOperations = userDeletionOperations;
    }

    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(
            @Valid @RequestBody UserRequestDTO dto) {

        User user = UserMapper.toModel(dto);

        User createdUser = userService.createUser(user);

        UserResponseDTO response = UserMapper.toResponseDTO(createdUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {

        List<User> users = userService.getAllUsers();

        List<UserResponseDTO> response = users.stream()
                .map(UserMapper::toResponseDTO)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(
            @PathVariable("id") Long id) {

        User user = userService.getUserById(id);

        UserResponseDTO response = UserMapper.toResponseDTO(user);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(
            @PathVariable("id") Long id,
            @Valid @RequestBody UserRequestDTO dto) {

        User user = UserMapper.toModel(dto);

        User updatedUser = userService.updateUser(id, user);

        UserResponseDTO response = UserMapper.toResponseDTO(updatedUser);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable("id") Long id) {

        userDeletionOperations.deleteUserSafely(id);

        return ResponseEntity.noContent().build();
    }
}
