package com.example.taskmanagement.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserTest {

    @Test
    void gettersAndSettersExposeAllProperties() {
        User user = new User();
        user.setId(8L);
        user.setName("Asha");
        user.setEmail("asha@example.com");

        assertEquals(8L, user.getId());
        assertEquals("Asha", user.getName());
        assertEquals("asha@example.com", user.getEmail());
    }
}
