
package com.example.taskmanagement.controller;

import com.example.taskmanagement.model.User;
import com.example.taskmanagement.dto.UserRequestDTO;
import com.example.taskmanagement.dto.UserResponseDTO;
import com.example.taskmanagement.mapper.UserMapper;
import com.example.taskmanagement.service.UserService;
import com.example.taskmanagement.service.TaskService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")

//Dependency Injection
public class UserController {

    private final UserService userService;
    private final TaskService taskService;

    public UserController(UserService userService,
                          TaskService taskService) {

        this.userService = userService;
        this.taskService = taskService;
    }

    // 1. Create User
    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(
            @Valid @RequestBody UserRequestDTO dto) {

        User user = UserMapper.toModel(dto);

        User newUser = userService.createUser(user);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(UserMapper.toResponseDTO(newUser));
    }

    // 2. Get All Users
    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {

        List<User> users = userService.getAllUsers();

        return ResponseEntity.ok(
                UserMapper.toResponseDTOList(users)
        );
    }

    // 3. Get User By ID
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(
            @PathVariable("id") Long id) {

        User user = userService.getUserById(id);

        return ResponseEntity.ok(
                UserMapper.toResponseDTO(user)
        );
    }

    // 4. Update User
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(
            @PathVariable("id") Long id,
            @Valid @RequestBody UserRequestDTO dto) {

        User user = UserMapper.toModel(dto);

        User updatedUser = userService.updateUser(id, user);

        return ResponseEntity.ok(
                UserMapper.toResponseDTO(updatedUser)
        );
    }

    // 5. Delete User
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable("id") Long id) {

        taskService.deleteUserSafely(id);

        return ResponseEntity.noContent().build();
    }
}
