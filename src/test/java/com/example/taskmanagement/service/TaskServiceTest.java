package com.example.taskmanagement.service;

import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskStatus;
import com.example.taskmanagement.model.User;
import com.example.taskmanagement.repository.TaskRepository;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserOperations userService;

    @InjectMocks
    private TaskService taskService;

    @Test
    void createTaskChecksUserAndSavesTask() {
        Task task = task(7L);
        when(userService.getUserById(7L)).thenReturn(user(7L));
        when(taskRepository.save(task)).thenReturn(task);

        assertSame(task, taskService.createTask(task));

        verify(userService).getUserById(7L);
        verify(taskRepository).save(task);
    }

    @Test
    void getAllTasksReturnsRepositoryResults() {
        List<Task> tasks = List.of(task(7L));
        when(taskRepository.findAll()).thenReturn(tasks);

        assertSame(tasks, taskService.getAllTasks());
    }

    @Test
    void getTaskByIdReturnsTask() {
        Task task = task(7L);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        assertSame(task, taskService.getTaskById(1L));
    }

    @Test
    void getTaskByIdReturnsNotFoundForMissingTask() {
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> taskService.getTaskById(1L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void updateTaskChangesFieldsAndChecksAssignee() {
        Task existing = task(7L);
        Task update = task(8L);
        update.setTitle("Updated");
        update.setStatus(TaskStatus.COMPLETED);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userService.getUserById(8L)).thenReturn(user(8L));

        Task result = taskService.updateTask(1L, update);

        assertSame(existing, result);
        assertEquals("Updated", existing.getTitle());
        assertEquals(TaskStatus.COMPLETED, existing.getStatus());
        assertEquals(8L, existing.getUserId());
        verify(taskRepository, never()).save(existing);
    }

    @Test
    void updateTaskReturnsNotFoundForMissingTask() {
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> taskService.updateTask(1L, task(7L))
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void deleteTaskDeletesExistingTask() {
        Task task = task(7L);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskService.deleteTask(1L);

        verify(taskRepository).delete(task);
    }

    @Test
    void getTasksByStatusUsesRepositoryFilter() {
        List<Task> tasks = List.of(task(7L));
        when(taskRepository.findByStatus(TaskStatus.PENDING)).thenReturn(tasks);

        assertSame(tasks, taskService.getTasksByStatus(TaskStatus.PENDING));
    }

    @Test
    void getTasksByUserIdChecksUserAndReturnsTasks() {
        List<Task> tasks = List.of(task(7L));
        when(userService.getUserById(7L)).thenReturn(user(7L));
        when(taskRepository.findByUserId(7L)).thenReturn(tasks);

        assertSame(tasks, taskService.getTasksByUserId(7L));

        verify(userService).getUserById(7L);
    }

    private Task task(Long userId) {
        Task task = new Task();
        task.setTitle("Task");
        task.setDescription("Description");
        task.setStatus(TaskStatus.PENDING);
        task.setUserId(userId);
        return task;
    }

    private User user(Long id) {
        User user = new User();
        user.setId(id);
        user.setName("Test User");
        user.setEmail("test@example.com");
        return user;
    }
}
