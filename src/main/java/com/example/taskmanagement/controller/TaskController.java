package com.example.taskmanagement.controller;

import com.example.taskmanagement.dto.TaskRequestDTO;
import com.example.taskmanagement.dto.TaskResponseDTO;
import com.example.taskmanagement.mapper.TaskMapper;
import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskStatus;
import com.example.taskmanagement.service.TaskOperations;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskOperations taskService;

    public TaskController(TaskOperations taskService) {

        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(
            @Valid @RequestBody TaskRequestDTO dto) {

        Task task = TaskMapper.toModel(dto);

        Task createdTask = taskService.createTask(task);

        TaskResponseDTO response = TaskMapper.toResponseDTO(createdTask);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<TaskResponseDTO>> getAllTasks() {

        List<Task> tasks = taskService.getAllTasks();

        List<TaskResponseDTO> response = tasks.stream()
                .map(TaskMapper::toResponseDTO)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> getTaskById(
            @PathVariable("id") Long id) {

        Task task = taskService.getTaskById(id);

        TaskResponseDTO response = TaskMapper.toResponseDTO(task);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> updateTask(
            @PathVariable("id") Long id,
            @Valid @RequestBody TaskRequestDTO dto) {

        Task task = TaskMapper.toModel(dto);

        Task updatedTask = taskService.updateTask(id, task);

        TaskResponseDTO response = TaskMapper.toResponseDTO(updatedTask);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable("id") Long id) {

        taskService.deleteTask(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<TaskResponseDTO>> getTasksByStatus(
            @PathVariable("status") TaskStatus status) {

        List<Task> tasks = taskService.getTasksByStatus(status);

        List<TaskResponseDTO> response = tasks.stream()
                .map(TaskMapper::toResponseDTO)
                .toList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TaskResponseDTO>> getTasksByUserId(
            @PathVariable("userId") Long userId) {

        List<Task> tasks = taskService.getTasksByUserId(userId);

        List<TaskResponseDTO> response = tasks.stream()
                .map(TaskMapper::toResponseDTO)
                .toList();

        return ResponseEntity.ok(response);
    }
}
