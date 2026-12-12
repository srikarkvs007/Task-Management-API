package com.example.taskmanagement.mapper;

import com.example.taskmanagement.dto.TaskRequestDTO;
import com.example.taskmanagement.dto.TaskResponseDTO;
import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TaskMapperTest {

    @Test
    void convertsRequestDtoToTaskModel() {
        TaskRequestDTO request = new TaskRequestDTO();
        request.setTitle("Read chapter");
        request.setDescription("Chapter 2");
        request.setStatus(TaskStatus.IN_PROGRESS);
        request.setUserId(6L);

        Task task = TaskMapper.toModel(request);

        assertEquals("Read chapter", task.getTitle());
        assertEquals("Chapter 2", task.getDescription());
        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
        assertEquals(6L, task.getUserId());
    }

    @Test
    void convertsTaskModelToResponseDto() {
        Task task = new Task();
        task.setId(14L);
        task.setTitle("Read chapter");
        task.setDescription("Chapter 2");
        task.setStatus(TaskStatus.COMPLETED);
        task.setUserId(6L);

        TaskResponseDTO response = TaskMapper.toResponseDTO(task);

        assertEquals(14L, response.getId());
        assertEquals("Read chapter", response.getTitle());
        assertEquals("Chapter 2", response.getDescription());
        assertEquals(TaskStatus.COMPLETED, response.getStatus());
        assertEquals(6L, response.getUserId());
    }
}
