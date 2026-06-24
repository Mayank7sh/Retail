package com.example.Backend.UserIdentity.service;

import com.example.Backend.UserIdentity.model.User;
import com.example.Backend.UserIdentity.model.UserStatus;
import com.example.Backend.UserIdentity.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> getAll() {
        return userRepository.findAll();
    }

    public User getById(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public User create(User u) {
        return userRepository.save(u);
    }

    public User updateStatus(Integer id, UserStatus status) {
        User u = getById(id);
        u.setStatus(status);
        return userRepository.save(u);
    }
}
