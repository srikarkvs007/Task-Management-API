package com.example.taskmanagement.service;

import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskStatus;

import java.util.List;

/** Application operations available to task API consumers. */
public interface TaskOperations {
    Task createTask(Task task);
    List<Task> getAllTasks();
    Task getTaskById(Long id);
    Task updateTask(Long id, Task updatedTask);
    void deleteTask(Long id);
    List<Task> getTasksByStatus(TaskStatus status);
    List<Task> getTasksByUserId(Long userId);
}
