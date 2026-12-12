package com.example.taskmanagement.repository;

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
class UserRepositoryIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void persistsFindsAndDeletesUser() {
        User user = new User();
        user.setName("Repository User");
        user.setEmail("repository@example.com");

        User saved = userRepository.saveAndFlush(user);

        assertThat(saved.getId()).isNotNull();
        assertThat(userRepository.findById(saved.getId()))
                .get()
                .extracting(User::getEmail)
                .isEqualTo("repository@example.com");
        assertThat(userRepository.findAll()).extracting(User::getId).contains(saved.getId());

        userRepository.deleteById(saved.getId());
        userRepository.flush();

        assertThat(userRepository.findById(saved.getId())).isEmpty();
    }
}
