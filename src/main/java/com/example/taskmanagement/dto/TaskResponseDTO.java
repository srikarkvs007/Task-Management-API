
package com.example.taskmanagement.dto;

import com.example.taskmanagement.model.TaskStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskResponseDTO {

    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private Long userId;

    public TaskResponseDTO() {
    }

    public TaskResponseDTO(Long id,
                           String title,
                           String description,
                           TaskStatus status,
                           Long userId) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.userId = userId;
    }

}
