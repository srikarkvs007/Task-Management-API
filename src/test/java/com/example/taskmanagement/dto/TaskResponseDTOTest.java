package com.example.taskmanagement.dto;

import com.example.taskmanagement.model.TaskStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TaskResponseDTOTest {

    @Test
    void noArgsConstructorAndSettersExposeAllProperties() {
        TaskResponseDTO dto = new TaskResponseDTO();
        dto.setId(12L);
        dto.setTitle("Write tests");
        dto.setDescription("Unit test description");
        dto.setStatus(TaskStatus.IN_PROGRESS);
        dto.setUserId(4L);

        assertEquals(12L, dto.getId());
        assertEquals("Write tests", dto.getTitle());
        assertEquals("Unit test description", dto.getDescription());
        assertEquals(TaskStatus.IN_PROGRESS, dto.getStatus());
        assertEquals(4L, dto.getUserId());
    }

    @Test
    void allArgsConstructorSetsAllProperties() {
        TaskResponseDTO dto = new TaskResponseDTO(
                12L, "Write tests", "Unit test description", TaskStatus.COMPLETED, 4L);

        assertEquals(12L, dto.getId());
        assertEquals("Write tests", dto.getTitle());
        assertEquals("Unit test description", dto.getDescription());
        assertEquals(TaskStatus.COMPLETED, dto.getStatus());
        assertEquals(4L, dto.getUserId());
    }
}
