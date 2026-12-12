package com.example.taskmanagement.dto;

import com.example.taskmanagement.model.TaskStatus;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskRequestDTOTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void gettersAndSettersExposeAllProperties() {
        TaskRequestDTO dto = validTask();

        assertEquals("Write tests", dto.getTitle());
        assertEquals("Unit test description", dto.getDescription());
        assertEquals(TaskStatus.PENDING, dto.getStatus());
        assertEquals(4L, dto.getUserId());
    }

    @Test
    void acceptsValidTaskRequest() {
        assertTrue(validator.validate(validTask()).isEmpty());
    }

    @Test
    void rejectsBlankTitleMissingStatusAndMissingUserId() {
        TaskRequestDTO dto = new TaskRequestDTO();
        dto.setTitle(" ");

        assertEquals(3, validator.validate(dto).size());
    }

    @Test
    void rejectsDescriptionLongerThan500Characters() {
        TaskRequestDTO dto = validTask();
        dto.setDescription("x".repeat(501));

        assertEquals(1, validator.validate(dto).size());
    }

    private TaskRequestDTO validTask() {
        TaskRequestDTO dto = new TaskRequestDTO();
        dto.setTitle("Write tests");
        dto.setDescription("Unit test description");
        dto.setStatus(TaskStatus.PENDING);
        dto.setUserId(4L);
        return dto;
    }
}
