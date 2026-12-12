package com.example.taskmanagement.service;

import com.example.taskmanagement.model.User;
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
class UserServiceIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void createsListsLoadsUpdatesAndDeletesUsersThroughJpa() {
        User user = new User();
        user.setName("Service User");
        user.setEmail("service@example.com");

        User created = userService.createUser(user);
        assertThat(created.getId()).isNotNull();
        assertThat(userService.getAllUsers()).extracting(User::getId).contains(created.getId());
        assertThat(userService.getUserById(created.getId()).getEmail()).isEqualTo("service@example.com");

        User changes = new User();
        changes.setName("Updated Service User");
        changes.setEmail("updated-service@example.com");
        userService.updateUser(created.getId(), changes);

        assertThat(userRepository.findById(created.getId()).orElseThrow().getName())
                .isEqualTo("Updated Service User");

        userService.deleteUser(created.getId());
        assertThat(userRepository.findById(created.getId())).isEmpty();
    }

    @Test
    void missingUserProducesNotFoundResponse() {
        assertThatThrownBy(() -> userService.getUserById(-1L))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("404 NOT_FOUND");
    }
}
