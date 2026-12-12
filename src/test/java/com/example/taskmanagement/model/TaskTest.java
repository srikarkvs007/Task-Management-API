package com.example.taskmanagement.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TaskTest {

    @Test
    void gettersAndSettersExposeAllProperties() {
        Task task = new Task();
        task.setId(12L);
        task.setTitle("Write tests");
        task.setDescription("Unit test description");
        task.setStatus(TaskStatus.IN_PROGRESS);
        task.setUserId(4L);

        assertEquals(12L, task.getId());
        assertEquals("Write tests", task.getTitle());
        assertEquals("Unit test description", task.getDescription());
        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
        assertEquals(4L, task.getUserId());
    }
}
