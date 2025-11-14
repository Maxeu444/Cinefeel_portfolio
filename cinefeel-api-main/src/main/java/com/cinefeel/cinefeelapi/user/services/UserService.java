package com.cinefeel.cinefeelapi.user.services;

import com.cinefeel.cinefeelapi.entities.User;
import com.cinefeel.cinefeelapi.user.repositories.UserRepository;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> allUsers() {
        List<User> users = new ArrayList<>();

        userRepository.findAll().forEach(users::add);

        return users;
    }

    public User updateUser(User existingUser, String id, String firstName, String lastName, String email, byte[] avatar, String avatarType) {
        existingUser.setFirstName(firstName);
        existingUser.setLastName(lastName);
        existingUser.setEmail(email);
        if (avatar != null) {
            if (avatar.length > 2 * 1024 * 1024) {
                throw new IllegalArgumentException("Avatar size too large. Max 2MB allowed");
            }
            existingUser.setAvatar(avatar);
            existingUser.setAvatarType(avatarType);
        }
        return userRepository.save(existingUser);
    }

    public void deleteUserById(Integer userId) {
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User with ID " + userId + " does not exist.");
        }
        userRepository.deleteById(userId);
    }
}
