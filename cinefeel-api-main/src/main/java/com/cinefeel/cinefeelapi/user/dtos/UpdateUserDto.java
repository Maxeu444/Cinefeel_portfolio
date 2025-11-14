package com.cinefeel.cinefeelapi.user.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter@Setter
public class UpdateUserDto {
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String avatar;
    private String avatarType;
    
}
