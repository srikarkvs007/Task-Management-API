package com.example.taskmanagement.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserRequestDTOTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void gettersAndSettersExposeNameAndEmail() {
        UserRequestDTO dto = new UserRequestDTO();
        dto.setName("Asha");
        dto.setEmail("asha@example.com");

        assertEquals("Asha", dto.getName());
        assertEquals("asha@example.com", dto.getEmail());
    }

    @Test
    void acceptsValidNameAndEmail() {
        UserRequestDTO dto = new UserRequestDTO();
        dto.setName("Asha");
        dto.setEmail("asha@example.com");

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void rejectsBlankNameAndInvalidEmail() {
        UserRequestDTO dto = new UserRequestDTO();
        dto.setName(" ");
        dto.setEmail("not-an-email");

        assertEquals(2, validator.validate(dto).size());
    }
}
