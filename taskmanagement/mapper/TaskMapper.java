
package com.example.taskmanagement.mapper;

import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.dto.TaskRequestDTO;
import com.example.taskmanagement.dto.TaskResponseDTO;

import java.util.ArrayList;
import java.util.List;

public final class TaskMapper {

    private TaskMapper() {
    }

    // 1. Convert Request DTO into Task Model
    public static Task toModel(TaskRequestDTO dto) {

        Task task = new Task();

        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setStatus(dto.getStatus());
        task.setUserId(dto.getUserId());

        return task;
    }

    // 2. Convert Task Model into Response DTO
    public static TaskResponseDTO toResponseDTO(Task task) {

        return new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getUserId()
        );
    }

    // 3. Convert List of Tasks into List of DTOs
    public static List<TaskResponseDTO> toResponseDTOList(
            List<Task> tasks) {

        List<TaskResponseDTO> response = new ArrayList<>();

        for (Task task : tasks) {
            response.add(toResponseDTO(task));
        }

        return response;
    }
}
