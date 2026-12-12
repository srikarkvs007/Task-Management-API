package com.example.taskmanagement.service;

/** User deletion operation that enforces task ownership rules. */
public interface UserDeletionOperations {
    void deleteUserSafely(Long userId);
}
