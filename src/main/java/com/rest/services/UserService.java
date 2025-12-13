package com.rest.services;

import com.rest.models.User;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Singleton
public class UserService {

    private final Map<Long, User> users = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Inject
    public UserService() {
        // Add some sample users
        createUser("john_doe", "john@example.com");
        createUser("jane_smith", "jane@example.com");
    }

    public User createUser(String username, String email) {
        Long id = idGenerator.getAndIncrement();
        User user = new User(id, username, email);
        users.put(id, user);
        return user;
    }

    public Optional<User> getUserById(Long id) {
        return Optional.ofNullable(users.get(id));
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    public Optional<User> updateUser(Long id, String username, String email) {
        User user = users.get(id);
        if (user == null) {
            return Optional.empty();
        }

        if (username != null) {
            user.setUsername(username);
        }
        if (email != null) {
            user.setEmail(email);
        }

        return Optional.of(user);
    }

    public boolean deleteUser(Long id) {
        return users.remove(id) != null;
    }
}