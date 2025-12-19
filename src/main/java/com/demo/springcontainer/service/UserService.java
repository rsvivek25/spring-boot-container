package com.demo.springcontainer.service;

import com.demo.springcontainer.dto.UserDTO;
import com.demo.springcontainer.entity.User;
import com.demo.springcontainer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * User Service - Business logic for User operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public User createUser(UserDTO userDTO) {
        log.info("Creating user with username: {}", userDTO.getUsername());
        
        User user = User.builder()
                .username(userDTO.getUsername())
                .email(userDTO.getEmail())
                .fullName(userDTO.getFullName())
                .isActive(userDTO.getIsActive() != null ? userDTO.getIsActive() : true)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User created successfully with ID: {}", savedUser.getId());
        return savedUser;
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        log.info("Fetching all users");
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long id) {
        log.info("Fetching user with ID: {}", id);
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserByUsername(String username) {
        log.info("Fetching user with username: {}", username);
        return userRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public List<User> getActiveUsers() {
        log.info("Fetching all active users");
        return userRepository.findByIsActiveTrue();
    }

    @Transactional
    public Optional<User> updateUser(Long id, UserDTO userDTO) {
        log.info("Updating user with ID: {}", id);
        
        return userRepository.findById(id).map(user -> {
            user.setUsername(userDTO.getUsername());
            user.setEmail(userDTO.getEmail());
            user.setFullName(userDTO.getFullName());
            if (userDTO.getIsActive() != null) {
                user.setIsActive(userDTO.getIsActive());
            }
            User updatedUser = userRepository.save(user);
            log.info("User updated successfully with ID: {}", updatedUser.getId());
            return updatedUser;
        });
    }

    @Transactional
    public boolean deleteUser(Long id) {
        log.info("Deleting user with ID: {}", id);
        
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            log.info("User deleted successfully with ID: {}", id);
            return true;
        }
        log.warn("User not found with ID: {}", id);
        return false;
    }
}
