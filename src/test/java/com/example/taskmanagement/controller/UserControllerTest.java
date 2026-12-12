package com.example.taskmanagement.controller;

import com.example.taskmanagement.dto.UserRequestDTO;
import com.example.taskmanagement.dto.UserResponseDTO;
import com.example.taskmanagement.model.User;
import com.example.taskmanagement.service.UserDeletionOperations;
import com.example.taskmanagement.service.UserOperations;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserControllerTest {

    private UserOperations userService;
    private UserDeletionOperations userDeletionOperations;
    private UserController controller;

    @BeforeEach
    void setUp() {
        userService = mock(UserOperations.class);
        userDeletionOperations = mock(UserDeletionOperations.class);
        controller = new UserController(userService, userDeletionOperations);
    }

    @Test
    void createUserMapsRequestAndReturnsCreatedResponse() {
        UserRequestDTO request = request("Asha", "asha@example.com");
        when(userService.createUser(any(User.class))).thenReturn(user(8L, "Asha", "asha@example.com"));

        ResponseEntity<UserResponseDTO> response = controller.createUser(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(8L, response.getBody().getId());
        assertEquals("asha@example.com", response.getBody().getEmail());
        verify(userService).createUser(argThat(user -> user.getName().equals("Asha")
                && user.getEmail().equals("asha@example.com")));
    }

    @Test
    void getAllUsersMapsResultsAndReturnsOk() {
        when(userService.getAllUsers()).thenReturn(List.of(user(8L, "Asha", "asha@example.com")));

        ResponseEntity<List<UserResponseDTO>> response = controller.getAllUsers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Asha", response.getBody().getFirst().getName());
    }

    @Test
    void getUserByIdMapsResultAndReturnsOk() {
        when(userService.getUserById(8L)).thenReturn(user(8L, "Asha", "asha@example.com"));

        ResponseEntity<UserResponseDTO> response = controller.getUserById(8L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(8L, response.getBody().getId());
        verify(userService).getUserById(8L);
    }

    @Test
    void updateUserMapsRequestAndReturnsUpdatedResponse() {
        UserRequestDTO request = request("Asha Updated", "new@example.com");
        when(userService.updateUser(org.mockito.ArgumentMatchers.eq(8L), any(User.class)))
                .thenReturn(user(8L, "Asha Updated", "new@example.com"));

        ResponseEntity<UserResponseDTO> response = controller.updateUser(8L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Asha Updated", response.getBody().getName());
        assertEquals("new@example.com", response.getBody().getEmail());
        verify(userService).updateUser(org.mockito.ArgumentMatchers.eq(8L), argThat(user ->
                user.getName().equals("Asha Updated") && user.getEmail().equals("new@example.com")));
    }

    @Test
    void deleteUserSafelyReturnsNoContent() {
        ResponseEntity<Void> response = controller.deleteUser(8L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(userDeletionOperations).deleteUserSafely(8L);
    }

    private UserRequestDTO request(String name, String email) {
        UserRequestDTO request = new UserRequestDTO();
        request.setName(name);
        request.setEmail(email);
        return request;
    }

    private User user(Long id, String name, String email) {
        User user = new User();
        user.setId(id);
        user.setName(name);
        user.setEmail(email);
        return user;
    }
}
