package com.example.taskmanagement.service;

import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskStatus;
import com.example.taskmanagement.model.User;
import com.example.taskmanagement.repository.TaskRepository;
import com.example.taskmanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("mysql-test")
@Transactional
class TaskServiceIntegrationTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private UserDeletionService userDeletionService;

    @Test
    void createsSearchesUpdatesAndDeletesTasksThroughJpa() {
        Long userId = createUser();
        Task created = taskService.createTask(task("Integration task", TaskStatus.PENDING, userId));

        assertThat(created.getId()).isNotNull();
        assertThat(taskService.getAllTasks()).extracting(Task::getId).contains(created.getId());
        assertThat(taskService.getTaskById(created.getId()).getTitle()).isEqualTo("Integration task");
        assertThat(taskService.getTasksByStatus(TaskStatus.PENDING))
                .extracting(Task::getId).contains(created.getId());
        assertThat(taskService.getTasksByUserId(userId))
                .extracting(Task::getId).contains(created.getId());

        Task changes = task("Updated integration task", TaskStatus.COMPLETED, userId);
        taskService.updateTask(created.getId(), changes);
        assertThat(taskRepository.findById(created.getId()).orElseThrow().getStatus())
                .isEqualTo(TaskStatus.COMPLETED);

        taskService.deleteTask(created.getId());
        assertThat(taskRepository.findById(created.getId())).isEmpty();
    }

    @Test
    void safelyDeletesUserWithoutTasksAndRejectsUserWithTasks() {
        Long userWithoutTasks = createUser();
        userDeletionService.deleteUserSafely(userWithoutTasks);
        assertThat(userRepository.findById(userWithoutTasks)).isEmpty();

        Long userWithTask = createUser();
        taskService.createTask(task("Keep owner", TaskStatus.PENDING, userWithTask));

        assertThatThrownBy(() -> userDeletionService.deleteUserSafely(userWithTask))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("409 CONFLICT");
    }

    @Test
    void missingTaskProducesNotFoundAndUnknownOwnerCannotCreateTask() {
        assertThatThrownBy(() -> taskService.getTaskById(-1L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404 NOT_FOUND");
        assertThatThrownBy(() -> taskService.createTask(task("Orphan", TaskStatus.PENDING, -1L)))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404 NOT_FOUND");
    }

    private Long createUser() {
        User user = new User();
        user.setName("Integration Owner");
        user.setEmail("owner-" + System.nanoTime() + "@example.com");
        return userService.createUser(user).getId();
    }

    private Task task(String title, TaskStatus status, Long userId) {
        Task task = new Task();
        task.setTitle(title);
        task.setDescription("Created in a service integration test");
        task.setStatus(status);
        task.setUserId(userId);
        return task;
    }
}
