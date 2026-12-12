package com.example.taskmanagement;

import com.example.taskmanagement.dto.TaskResponseDTO;
import com.example.taskmanagement.dto.UserResponseDTO;
import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskStatus;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mockStatic;

class CoverageContractTest {

    @Test
    void responseDtosExposeAndUpdateTheirProperties() {
        TaskResponseDTO task = new TaskResponseDTO();
        task.setId(3L);
        task.setTitle("Task");
        task.setDescription("Description");
        task.setStatus(TaskStatus.IN_PROGRESS);
        task.setUserId(5L);

        UserResponseDTO user = new UserResponseDTO();
        user.setId(5L);
        user.setName("User");
        user.setEmail("user@example.com");

        assertAll(
                () -> assertEquals(3L, task.getId()),
                () -> assertEquals("Task", task.getTitle()),
                () -> assertEquals("Description", task.getDescription()),
                () -> assertEquals(TaskStatus.IN_PROGRESS, task.getStatus()),
                () -> assertEquals(5L, task.getUserId()),
                () -> assertEquals(5L, user.getId()),
                () -> assertEquals("User", user.getName()),
                () -> assertEquals("user@example.com", user.getEmail())
        );
    }

    @Test
    void taskEntityAllowsSettingItsGeneratedId() {
        Task task = new Task();
        task.setId(9L);

        assertEquals(9L, task.getId());
    }

    @Test
    void mainDelegatesStartupToSpringApplication() {
        String[] args = {"--spring.main.web-application-type=none"};

        try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
            TaskManagementApplication.main(args);
            springApplication.verify(() -> SpringApplication.run(TaskManagementApplication.class, args));
        }
    }
}
