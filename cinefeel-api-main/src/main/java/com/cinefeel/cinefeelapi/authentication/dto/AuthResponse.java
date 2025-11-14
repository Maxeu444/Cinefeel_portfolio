package com.cinefeel.cinefeelapi.authentication.dto;

import com.cinefeel.cinefeelapi.entities.User;
import com.cinefeel.cinefeelapi.user.dtos.UserDto;

public class AuthResponse {
    private UserDto user;

    public UserDto getUser() {
        return user;
    }

    public AuthResponse setUser(User user) {
        this.user = new UserDto(user);
        return this;
    }
}