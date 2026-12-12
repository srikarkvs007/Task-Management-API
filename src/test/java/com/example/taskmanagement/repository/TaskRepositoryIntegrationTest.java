package com.example.taskmanagement.repository;

import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskStatus;
import com.example.taskmanagement.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("mysql-test")
@Transactional
class TaskRepositoryIntegrationTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void persistsTaskAndFindsTasksByStatusAndUser() {
        User user = new User();
        user.setName("Task Owner");
        user.setEmail("owner@example.com");
        Long userId = userRepository.saveAndFlush(user).getId();

        Task task = new Task();
        task.setTitle("Repository task");
        task.setDescription("Saved through JPA");
        task.setStatus(TaskStatus.IN_PROGRESS);
        task.setUserId(userId);
        Task saved = taskRepository.saveAndFlush(task);

        assertThat(saved.getId()).isNotNull();
        assertThat(taskRepository.findByStatus(TaskStatus.IN_PROGRESS))
                .extracting(Task::getId)
                .contains(saved.getId());
        assertThat(taskRepository.findByUserId(userId))
                .extracting(Task::getId)
                .contains(saved.getId());
        assertThat(taskRepository.existsByUserId(userId)).isTrue();
        assertThat(taskRepository.existsByUserId(userId + 1)).isFalse();
    }
}
