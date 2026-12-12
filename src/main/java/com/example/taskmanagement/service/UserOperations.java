package com.example.taskmanagement.service;

import com.example.taskmanagement.model.User;

import java.util.List;

/** Application operations available to user and task use cases. */
public interface UserOperations {
    User createUser(User user);
    List<User> getAllUsers();
    User getUserById(Long id);
    User updateUser(Long id, User updatedUser);
    void deleteUser(Long id);
}
