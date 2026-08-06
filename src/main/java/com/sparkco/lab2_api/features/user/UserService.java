package com.sparkco.lab2_api.features.user;

import java.util.List;

import org.springframework.stereotype.Service;

/**
 * Application user rules for registration, lookup, administration, and password updates.
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User registerUser(User user) {
        return userRepository.save(user);
    }

    /**
     * Lab 5 Branch 8: update the password for the authenticated account only.
     *
     * <p>Looks up the user by {@code username} (from {@code Principal.getName()}), stores the
     * new password (still plain text until the BCrypt branches), and clears
     * {@code passwordChangeRequired} so Branch 7's success handler no longer forces
     * {@code /change-password} on the next login.
     *
     * @param username the authenticated username
     * @param newPassword the new password value to store
     * @return the saved user
     */
    public User changePassword(String username, String newPassword) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setPassword(newPassword);
        user.setPasswordChangeRequired(false);
        return userRepository.save(user);
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    public User updateUserRole(Integer userId, String role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setRole(role);
        return userRepository.save(user);
    }

    public User toggleUserEnabled(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setEnabled(!user.isEnabled());
        return userRepository.save(user);
    }

    public void deleteUser(Integer userId) {
        userRepository.deleteById(userId);
    }
}
