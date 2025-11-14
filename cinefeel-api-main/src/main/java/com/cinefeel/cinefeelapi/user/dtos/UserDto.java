package com.cinefeel.cinefeelapi.user.dtos;

import java.util.Base64;

import com.cinefeel.cinefeelapi.entities.User;

import lombok.Getter;
import lombok.Setter;

@Getter@Setter
public class UserDto {
  private Integer id;
  private String firstName;
  private String lastName;
  private String email;
  private String avatar;
  private String avatarType;
  private String createdAt;

  public UserDto(User user) {
    this.id = user.getId();
    this.firstName = user.getFirstName();
    this.lastName = user.getLastName();
    this.email = user.getEmail();
    this.avatar = user.getAvatar() != null ? Base64.getEncoder().encodeToString(user.getAvatar()) : null;
    this.avatarType = user.getAvatarType();
    this.createdAt = user.getCreatedAt().toString();
  }
}
