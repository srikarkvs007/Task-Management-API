
package com.example.taskmanagement.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserResponseDTO {

    private Long id;
    private String name;
    private String email;

    public UserResponseDTO() {
    }

    public UserResponseDTO(Long id, String name,
                           String email) {

        this.id = id;
        this.name = name;
        this.email = email;
    }

}
