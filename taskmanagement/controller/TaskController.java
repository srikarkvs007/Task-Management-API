
package com.example.taskmanagement.controller;

import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskStatus;
import com.example.taskmanagement.dto.TaskRequestDTO;
import com.example.taskmanagement.dto.TaskResponseDTO;
import com.example.taskmanagement.mapper.TaskMapper;
import com.example.taskmanagement.service.TaskService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")

//Dependency Injection
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // 1. Create Task
    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(
            @Valid @RequestBody TaskRequestDTO dto) {

        Task task = TaskMapper.toModel(dto);

        Task newTask = taskService.createTask(task);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(TaskMapper.toResponseDTO(newTask));
    }

    // 2. Get All Tasks
    @GetMapping
    public ResponseEntity<List<TaskResponseDTO>> getAllTasks() {

        List<Task> tasks = taskService.getAllTasks();

        return ResponseEntity.ok(
                TaskMapper.toResponseDTOList(tasks)
        );
    }

    // 3. Get Task By ID
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> getTaskById(
            @PathVariable("id") Long id) {

        Task task = taskService.getTaskById(id);

        return ResponseEntity.ok(
                TaskMapper.toResponseDTO(task)
        );
    }

    // 4. Update Task
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> updateTask(
            @PathVariable("id") Long id,
            @Valid @RequestBody TaskRequestDTO dto) {

        Task task = TaskMapper.toModel(dto);

        Task updatedTask = taskService.updateTask(id, task);

        return ResponseEntity.ok(
                TaskMapper.toResponseDTO(updatedTask)
        );
    }

    // 5. Delete Task
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable("id") Long id) {

        taskService.deleteTask(id);

        return ResponseEntity.noContent().build();
    }

    // 6. Search Tasks By Status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<TaskResponseDTO>> getTasksByStatus(
            @PathVariable("status") TaskStatus status) {

        List<Task> tasks = taskService.getTasksByStatus(status);

        return ResponseEntity.ok(
                TaskMapper.toResponseDTOList(tasks)
        );
    }

    // 7. Search Tasks By User ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TaskResponseDTO>> getTasksByUserId(
            @PathVariable("userId") Long userId) {

        List<Task> tasks = taskService.getTasksByUserId(userId);

        return ResponseEntity.ok(
                TaskMapper.toResponseDTOList(tasks)
        );
    }
}
