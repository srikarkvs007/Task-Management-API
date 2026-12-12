package com.example.taskmanagement;

import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.repository.UserRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("mysql-test")
class TaskApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void clearDatabase() {
        taskRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void userEndpointsSupportCreateReadUpdateAndDelete() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/users")
                        .contentType("application/json")
                        .content("""
                                {"name":"Test User","email":"test@example.com"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test User"))
                .andReturn();
        long userId = idFrom(created);

        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@example.com"));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(userId));

        mockMvc.perform(put("/api/users/{id}", userId)
                        .contentType("application/json")
                        .content("""
                                {"name":"Updated User","email":"updated@example.com"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated User"))
                .andExpect(jsonPath("$.email").value("updated@example.com"));

        mockMvc.perform(delete("/api/users/{id}", userId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isNotFound());
    }

    @Test
    void taskEndpointsSupportCreateSearchUpdateAndDelete() throws Exception {
        long userId = createUser();
        MvcResult created = mockMvc.perform(post("/api/tasks")
                        .contentType("application/json")
                        .content(taskJson("First task", "PENDING", userId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("First task"))
                .andReturn();
        long taskId = idFrom(created);

        mockMvc.perform(get("/api/tasks/{id}", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(userId));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(taskId));

        mockMvc.perform(get("/api/tasks/status/PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(taskId));

        mockMvc.perform(get("/api/tasks/user/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value(userId));

        mockMvc.perform(put("/api/tasks/{id}", taskId)
                        .contentType("application/json")
                        .content(taskJson("Updated task", "COMPLETED", userId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated task"))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(get("/api/tasks/status/COMPLETED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(taskId));

        mockMvc.perform(delete("/api/tasks/{id}", taskId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/tasks/{id}", taskId))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidRequestsReturnClientErrorsAndTaskAssignmentIsChecked() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType("application/json")
                        .content("""
                                {"name":"","email":"invalid-email"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists());

        mockMvc.perform(post("/api/tasks")
                        .contentType("application/json")
                        .content(taskJson("Orphan task", "PENDING", 99999L)))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/tasks/status/NOT_A_STATUS"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/users/not-a-number"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/users")
                        .contentType("application/json")
                        .content("{"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void userWithTasksCannotBeDeleted() throws Exception {
        long userId = createUser();
        mockMvc.perform(post("/api/tasks")
                        .contentType("application/json")
                        .content(taskJson("Assigned task", "PENDING", userId)))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/users/{id}", userId))
                .andExpect(status().isConflict());
    }

    private long createUser() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/users")
                        .contentType("application/json")
                        .content("""
                                {"name":"Test User","email":"test@example.com"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        return idFrom(result);
    }

    private long idFrom(MvcResult result) throws Exception {
        String body = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        JsonNode json = objectMapper.readTree(body);
        return json.path("id").asLong();
    }

    private String taskJson(String title, String status, long userId) {
        return """
                {"title":"%s","description":"Test description","status":"%s","userId":%d}
                """.formatted(title, status, userId);
    }
}
