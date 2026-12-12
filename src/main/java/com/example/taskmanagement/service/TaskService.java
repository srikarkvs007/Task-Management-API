package com.example.taskmanagement.service;

import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskStatus;
import com.example.taskmanagement.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
public class TaskService implements TaskOperations {

    private final TaskRepository taskRepository;
    private final UserOperations userService;

    public TaskService(
            TaskRepository taskRepository,
            UserOperations userService) {

        this.taskRepository = taskRepository;
        this.userService = userService;
    }

    @Override
    @Transactional
    public Task createTask(Task task) {

        userService.getUserById(task.getUserId());

        return taskRepository.save(task);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> getAllTasks() {

        return taskRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Task getTaskById(Long id) {

        return findTaskById(id);
    }

    @Override
    @Transactional
    public Task updateTask(Long id, Task updatedTask) {

        Task existingTask = findTaskById(id);

        userService.getUserById(updatedTask.getUserId());

        existingTask.setTitle(updatedTask.getTitle());
        existingTask.setDescription(updatedTask.getDescription());
        existingTask.setStatus(updatedTask.getStatus());
        existingTask.setUserId(updatedTask.getUserId());

        return existingTask;
    }

    @Override
    @Transactional
    public void deleteTask(Long id) {

        Task existingTask = findTaskById(id);

        taskRepository.delete(existingTask);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> getTasksByStatus(TaskStatus status) {

        return taskRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> getTasksByUserId(Long userId) {

        userService.getUserById(userId);

        return taskRepository.findByUserId(userId);
    }

    private Task findTaskById(Long id) {

        return taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Task not found with ID: " + id
                ));
    }
}
