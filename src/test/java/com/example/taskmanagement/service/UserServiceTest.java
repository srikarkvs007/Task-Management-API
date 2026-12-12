package com.example.taskmanagement.service;

import com.example.taskmanagement.model.User;
import com.example.taskmanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void createUserSavesUser() {
        User user = user("test@example.com");
        when(userRepository.save(user)).thenReturn(user);

        assertSame(user, userService.createUser(user));
    }

    @Test
    void getAllUsersReturnsRepositoryResults() {
        List<User> users = List.of(user("test@example.com"));
        when(userRepository.findAll()).thenReturn(users);

        assertSame(users, userService.getAllUsers());
    }

    @Test
    void getUserByIdReturnsUser() {
        User user = user("test@example.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertSame(user, userService.getUserById(1L));
    }

    @Test
    void getUserByIdReturnsNotFoundForMissingUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.getUserById(1L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void updateUserChangesNameAndEmail() {
        User existing = user("old@example.com");
        User update = user("new@example.com");
        update.setName("Updated User");
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        User result = userService.updateUser(1L, update);

        assertSame(existing, result);
        assertEquals("Updated User", existing.getName());
        assertEquals("new@example.com", existing.getEmail());
    }

    @Test
    void updateUserReturnsNotFoundForMissingUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.updateUser(1L, user("new@example.com"))
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void deleteUserDeletesExistingUser() {
        User user = user("test@example.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.deleteUser(1L);

        verify(userRepository).delete(user);
    }

    private User user(String email) {
        User user = new User();
        user.setName("Test User");
        user.setEmail(email);
        return user;
    }
}
