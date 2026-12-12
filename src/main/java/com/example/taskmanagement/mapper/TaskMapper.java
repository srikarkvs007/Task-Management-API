
package com.example.taskmanagement.mapper;

import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.dto.TaskRequestDTO;
import com.example.taskmanagement.dto.TaskResponseDTO;

public final class TaskMapper {

    private TaskMapper() {
    }
    public static Task toModel(TaskRequestDTO dto) {

        Task task = new Task();

        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setStatus(dto.getStatus());
        task.setUserId(dto.getUserId());

        return task;
    }
    public static TaskResponseDTO toResponseDTO(Task task) {

        return new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getUserId()
        );
    }

}
