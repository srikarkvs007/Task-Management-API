package com.example.taskmanagement.service;

import com.example.taskmanagement.model.User;
import com.example.taskmanagement.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDeletionServiceTest {

    @Mock
    private UserOperations userOperations;

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private UserDeletionService userDeletionService;

    @Test
    void rejectsDeletionWhenUserHasTasks() {
        when(userOperations.getUserById(7L)).thenReturn(new User());
        when(taskRepository.existsByUserId(7L)).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userDeletionService.deleteUserSafely(7L)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(userOperations, never()).deleteUser(7L);
    }

    @Test
    void deletesUserWhenThereAreNoTasks() {
        when(userOperations.getUserById(7L)).thenReturn(new User());
        when(taskRepository.existsByUserId(7L)).thenReturn(false);

        userDeletionService.deleteUserSafely(7L);

        verify(userOperations).deleteUser(7L);
        verify(taskRepository).flush();
    }

    @Test
    void mapsDatabaseConstraintFailureToConflict() {
        when(userOperations.getUserById(7L)).thenReturn(new User());
        when(taskRepository.existsByUserId(7L)).thenReturn(false);
        doThrow(new DataIntegrityViolationException("foreign key"))
                .when(taskRepository).flush();

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userDeletionService.deleteUserSafely(7L)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }
}
