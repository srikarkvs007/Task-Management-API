
package com.example.taskmanagement.mapper;

import com.example.taskmanagement.model.User;
import com.example.taskmanagement.dto.UserRequestDTO;
import com.example.taskmanagement.dto.UserResponseDTO;

import java.util.ArrayList;
import java.util.List;

public final class UserMapper {

    private UserMapper() {
    }

    // 1. Convert Request DTO into User Model
    public static User toModel(UserRequestDTO dto) {

        User user = new User();

        user.setName(dto.getName());
        user.setEmail(dto.getEmail());

        return user;
    }

    // 2. Convert User Model into Response DTO
    public static UserResponseDTO toResponseDTO(User user) {

        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }

    // 3. Convert List of Users into List of DTOs
    public static List<UserResponseDTO> toResponseDTOList(
            List<User> users) {

        List<UserResponseDTO> response = new ArrayList<>();

        for (User user : users) {
            response.add(toResponseDTO(user));
        }

        return response;
    }
}
