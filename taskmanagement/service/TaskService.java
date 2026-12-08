
package com.example.taskmanagement.service;

import com.example.taskmanagement.model.Task;
import com.example.taskmanagement.model.TaskStatus;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TaskService {

    private final List<Task> tasks = new ArrayList<>();

    private final AtomicLong idGenerator = new AtomicLong();

    private final UserService userService;

    // Constructor-based Dependency Injection
    public TaskService(UserService userService) {
        this.userService = userService;
    }

    // 1. Create Task
public Task createTask(Task task) {

        synchronized (userService) {

            userService.getUserById(task.getUserId());

            Task newTask = new Task(
                    idGenerator.incrementAndGet(),
                    task.getTitle(),
                    task.getDescription(),
                    task.getStatus(),
                    task.getUserId()
            );

            tasks.add(newTask);

            return copyTask(newTask);
        }
    }

    // 2. Get All Tasks
    public List<Task> getAllTasks() {

        synchronized (userService) {

            List<Task> result = new ArrayList<>();

            for (Task task : tasks) {
                result.add(copyTask(task));
            }

            return result;
        }
    }

    // 3. Get Task By ID
    public Task getTaskById(Long id) {

        synchronized (userService) {
            return copyTask(findTaskById(id));
        }
    }

    // 4. Update Task
    public Task updateTask(Long id, Task updatedTask) {

        synchronized (userService) {

            Task existingTask = findTaskById(id);

            userService.getUserById(updatedTask.getUserId());

            existingTask.setTitle(updatedTask.getTitle());
            existingTask.setDescription(updatedTask.getDescription());
            existingTask.setStatus(updatedTask.getStatus());
            existingTask.setUserId(updatedTask.getUserId());

            return copyTask(existingTask);
        }
    }

    // 5. Delete Task
    public void deleteTask(Long id) {

        synchronized (userService) {

            Task task = findTaskById(id);

            tasks.remove(task);
        }
    }

    // 6. Search Tasks By Status
    public List<Task> getTasksByStatus(TaskStatus status) {

        synchronized (userService) {

            List<Task> result = new ArrayList<>();

            for (Task task : tasks) {

                if (task.getStatus() == status) {
                    result.add(copyTask(task));
                }
            }

            return result;
        }
    }

    // 7. Search Tasks By User ID
    public List<Task> getTasksByUserId(Long userId) {

        synchronized (userService) {

            userService.getUserById(userId);

            List<Task> result = new ArrayList<>();

            for (Task task : tasks) {

                if (task.getUserId().equals(userId)) {
                    result.add(copyTask(task));
                }
            }

            return result;
        }
    }

    // 8. Check Whether a User Has Tasks
    public boolean hasTasksForUser(Long userId) {

        synchronized (userService) {

            for (Task task : tasks) {

                if (task.getUserId().equals(userId)) {
                    return true;
                }
            }

            return false;
        }
    }

    // 9. Safely Delete User
public void deleteUserSafely(Long userId) {

        synchronized (userService) {

            userService.getUserById(userId);

            if (hasTasksForUser(userId)) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Cannot delete user with assigned tasks"
                );
            }

            userService.deleteUser(userId);
        }
    }

    // Internal helper method
    private Task findTaskById(Long id) {

        for (Task task : tasks) {

            if (task.getId().equals(id)) {
                return task;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Task not found with ID: " + id
        );
    }

    // Return a separate copy of a task
    private Task copyTask(Task task) {

        return new Task(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getUserId()
        );
    }
}
