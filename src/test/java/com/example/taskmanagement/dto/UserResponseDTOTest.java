package com.example.taskmanagement.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserResponseDTOTest {

    @Test
    void noArgsConstructorAndSettersExposeAllProperties() {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(8L);
        dto.setName("Asha");
        dto.setEmail("asha@example.com");

        assertEquals(8L, dto.getId());
        assertEquals("Asha", dto.getName());
        assertEquals("asha@example.com", dto.getEmail());
    }

    @Test
    void allArgsConstructorSetsAllProperties() {
        UserResponseDTO dto = new UserResponseDTO(8L, "Asha", "asha@example.com");

        assertEquals(8L, dto.getId());
        assertEquals("Asha", dto.getName());
        assertEquals("asha@example.com", dto.getEmail());
    }
}
