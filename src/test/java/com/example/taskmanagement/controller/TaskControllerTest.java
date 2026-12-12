package com.example.taskmanagement.controller;

import com.example.taskmanagement.dto.TaskRequestDTO;
import com.example.taskmanagement.dto.TaskResponseDTO;
import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskStatus;
import com.example.taskmanagement.service.TaskOperations;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TaskControllerTest {

    private TaskOperations taskService;
    private TaskController controller;

    @BeforeEach
    void setUp() {
        taskService = mock(TaskOperations.class);
        controller = new TaskController(taskService);
    }

    @Test
    void createTaskMapsRequestAndReturnsCreatedResponse() {
        TaskRequestDTO request = request("Write tests", TaskStatus.PENDING, 4L);
        Task saved = task(12L, "Write tests", TaskStatus.PENDING, 4L);
        when(taskService.createTask(org.mockito.ArgumentMatchers.any(Task.class))).thenReturn(saved);

        ResponseEntity<TaskResponseDTO> response = controller.createTask(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(12L, response.getBody().getId());
        assertEquals("Write tests", response.getBody().getTitle());
        assertEquals(4L, response.getBody().getUserId());
        verify(taskService).createTask(org.mockito.ArgumentMatchers.argThat(task ->
                task.getTitle().equals("Write tests") && task.getUserId().equals(4L)));
    }

    @Test
    void getAllTasksMapsResultsAndReturnsOk() {
        when(taskService.getAllTasks()).thenReturn(List.of(task(12L, "Task", TaskStatus.PENDING, 4L)));

        ResponseEntity<List<TaskResponseDTO>> response = controller.getAllTasks();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Task", response.getBody().getFirst().getTitle());
    }

    @Test
    void getTaskByIdMapsResultAndReturnsOk() {
        when(taskService.getTaskById(12L)).thenReturn(task(12L, "Task", TaskStatus.PENDING, 4L));

        ResponseEntity<TaskResponseDTO> response = controller.getTaskById(12L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(12L, response.getBody().getId());
        verify(taskService).getTaskById(12L);
    }

    @Test
    void updateTaskMapsRequestAndReturnsUpdatedResponse() {
        TaskRequestDTO request = request("Updated", TaskStatus.COMPLETED, 4L);
        when(taskService.updateTask(org.mockito.ArgumentMatchers.eq(12L), org.mockito.ArgumentMatchers.any(Task.class)))
                .thenReturn(task(12L, "Updated", TaskStatus.COMPLETED, 4L));

        ResponseEntity<TaskResponseDTO> response = controller.updateTask(12L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Updated", response.getBody().getTitle());
        assertEquals(TaskStatus.COMPLETED, response.getBody().getStatus());
        verify(taskService).updateTask(org.mockito.ArgumentMatchers.eq(12L), org.mockito.ArgumentMatchers.argThat(task ->
                task.getTitle().equals("Updated") && task.getStatus() == TaskStatus.COMPLETED));
    }

    @Test
    void deleteTaskReturnsNoContent() {
        ResponseEntity<Void> response = controller.deleteTask(12L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(taskService).deleteTask(12L);
    }

    @Test
    void getTasksByStatusMapsResultsAndReturnsOk() {
        when(taskService.getTasksByStatus(TaskStatus.IN_PROGRESS))
                .thenReturn(List.of(task(12L, "Task", TaskStatus.IN_PROGRESS, 4L)));

        ResponseEntity<List<TaskResponseDTO>> response = controller.getTasksByStatus(TaskStatus.IN_PROGRESS);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(TaskStatus.IN_PROGRESS, response.getBody().getFirst().getStatus());
        verify(taskService).getTasksByStatus(TaskStatus.IN_PROGRESS);
    }

    @Test
    void getTasksByUserIdMapsResultsAndReturnsOk() {
        when(taskService.getTasksByUserId(4L)).thenReturn(List.of(task(12L, "Task", TaskStatus.PENDING, 4L)));

        ResponseEntity<List<TaskResponseDTO>> response = controller.getTasksByUserId(4L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(4L, response.getBody().getFirst().getUserId());
        verify(taskService).getTasksByUserId(4L);
    }

    private TaskRequestDTO request(String title, TaskStatus status, Long userId) {
        TaskRequestDTO request = new TaskRequestDTO();
        request.setTitle(title);
        request.setDescription("Description");
        request.setStatus(status);
        request.setUserId(userId);
        return request;
    }

    private Task task(Long id, String title, TaskStatus status, Long userId) {
        Task task = new Task();
        task.setId(id);
        task.setTitle(title);
        task.setDescription("Description");
        task.setStatus(status);
        task.setUserId(userId);
        return task;
    }
}
