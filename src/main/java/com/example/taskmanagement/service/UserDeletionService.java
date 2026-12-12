package com.example.taskmanagement.service;

import com.example.taskmanagement.repository.TaskRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserDeletionService implements UserDeletionOperations {

    private final UserOperations userOperations;
    private final TaskRepository taskRepository;

    public UserDeletionService(UserOperations userOperations, TaskRepository taskRepository) {
        this.userOperations = userOperations;
        this.taskRepository = taskRepository;
    }

    @Override
    @Transactional
    public void deleteUserSafely(Long userId) {
        userOperations.getUserById(userId);

        if (taskRepository.existsByUserId(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete user with existing tasks"
            );
        }

        try {
            userOperations.deleteUser(userId);
            taskRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete user with existing tasks"
            );
        }
    }
}
