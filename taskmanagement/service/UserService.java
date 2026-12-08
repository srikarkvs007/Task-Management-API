
package com.example.taskmanagement.service;

import com.example.taskmanagement.model.User;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class UserService {

    private final List<User> users = new ArrayList<>();

    private final AtomicLong idGenerator = new AtomicLong(0);

    // 1. Create User
    public synchronized User createUser(User user) {

        User newUser = new User(
                idGenerator.incrementAndGet(),
                user.getName(),
                user.getEmail()
        );

        users.add(newUser);

        return copyUser(newUser);
    }

    // 2. Get All Users
    public synchronized List<User> getAllUsers() {

        List<User> result = new ArrayList<>();

        for (User user : users) {
            result.add(copyUser(user));
        }

        return result;
    }

    // 3. Get User By ID
    public synchronized User getUserById(Long id) {

        return copyUser(findUserById(id));
    }

    // 4. Update User
    public synchronized User updateUser(
            Long id, User updatedUser) {

        User existingUser = findUserById(id);

        existingUser.setName(updatedUser.getName());
        existingUser.setEmail(updatedUser.getEmail());

        return copyUser(existingUser);
    }

    // 5. Delete User
    synchronized void deleteUser(Long id) {

        User user = findUserById(id);

        users.remove(user);
    }

    // Internal helper method
    private User findUserById(Long id) {

        for (User user : users) {

            if (user.getId().equals(id)) {
                return user;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "User not found with ID: " + id
        );
    }

    // Return a separate copy of a user
    private User copyUser(User user) {

        return new User(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }
}
