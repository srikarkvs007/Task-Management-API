package com.example.taskmanagement.dto;

import com.example.taskmanagement.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskRequestDTO {

    @NotBlank(message = "Title is required")
    private String title;

    @Size(max = 500)
    private String description;

    @NotNull(message = "Status is required")
    private TaskStatus status;

    @Positive
    @NotNull(message = "User ID is required")
    private Long userId;
}
