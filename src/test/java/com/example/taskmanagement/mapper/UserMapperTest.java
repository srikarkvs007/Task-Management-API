package com.example.taskmanagement.mapper;

import com.example.taskmanagement.dto.UserRequestDTO;
import com.example.taskmanagement.dto.UserResponseDTO;
import com.example.taskmanagement.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserMapperTest {

    @Test
    void convertsRequestDtoToUserModel() {
        UserRequestDTO request = new UserRequestDTO();
        request.setName("Asha");
        request.setEmail("asha@example.com");

        User user = UserMapper.toModel(request);

        assertEquals("Asha", user.getName());
        assertEquals("asha@example.com", user.getEmail());
    }

    @Test
    void convertsUserModelToResponseDto() {
        User user = new User();
        user.setId(8L);
        user.setName("Asha");
        user.setEmail("asha@example.com");

        UserResponseDTO response = UserMapper.toResponseDTO(user);

        assertEquals(8L, response.getId());
        assertEquals("Asha", response.getName());
        assertEquals("asha@example.com", response.getEmail());
    }
}
