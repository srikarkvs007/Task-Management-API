
package com.example.taskmanagement.mapper;

import com.example.taskmanagement.model.User;
import com.example.taskmanagement.dto.UserRequestDTO;
import com.example.taskmanagement.dto.UserResponseDTO;

public final class UserMapper {

    private UserMapper() {
    }
    public static User toModel(UserRequestDTO dto) {

        User user = new User();

        user.setName(dto.getName());
        user.setEmail(dto.getEmail());

        return user;
    }
    public static UserResponseDTO toResponseDTO(User user) {

        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }

}
