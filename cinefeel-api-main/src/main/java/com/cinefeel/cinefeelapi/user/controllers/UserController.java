package com.cinefeel.cinefeelapi.user.controllers;

import com.cinefeel.cinefeelapi.entities.User;
import com.cinefeel.cinefeelapi.user.dtos.UpdateUserDto;
import com.cinefeel.cinefeelapi.user.dtos.UserDto;
import com.cinefeel.cinefeelapi.user.services.UserService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequestMapping("/users")
@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> authenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        User currentUser = (User) authentication.getPrincipal();

        return ResponseEntity.ok(new UserDto(currentUser));
    }

    @GetMapping("/")
    public ResponseEntity<List<User>> allUsers() {
        List<User> users = userService.allUsers();

        return ResponseEntity.ok(users);
    }

    @PatchMapping("/me")
    public ResponseEntity<Map<String, Object>> updateAuthenticatedUser(@RequestBody UpdateUserDto dto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();

        byte[] avatarData = null;

        try {
            if (dto.getAvatar() != null && !dto.getAvatar().isEmpty()) {
                avatarData = Base64.getDecoder().decode(dto.getAvatar());
            }

            User updatedUser = userService.updateUser(
                currentUser,
                dto.getId(),
                dto.getFirstName(),
                dto.getLastName(),
                dto.getEmail(),
                avatarData,
                dto.getAvatarType()
            );

            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", updatedUser.getId());
            userMap.put("firstName", updatedUser.getFirstName());
            userMap.put("lastName", updatedUser.getLastName());
            userMap.put("email", updatedUser.getEmail());
            userMap.put("avatar", updatedUser.getAvatar() != null
                    ? Base64.getEncoder().encodeToString(updatedUser.getAvatar())
                    : null);
            userMap.put("avatarType", updatedUser.getAvatarType());
            userMap.put("createdAt", updatedUser.getCreatedAt() != null
                    ? updatedUser.getCreatedAt().toString()
                    : null);

            return ResponseEntity.ok(Map.of("user", userMap));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage()
            ));

        } catch (Exception e) {

            return ResponseEntity.internalServerError().body(Map.of("error", "Une erreur est survenue lors de la mise à jour de l'utilisateur"));
            
        }
    }

    @GetMapping("/me/avatar")
    public ResponseEntity<byte[]> getAvatar() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();

        if (currentUser.getAvatar() == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .header("Content-Type", currentUser.getAvatarType())
                .body(currentUser.getAvatar());
    }

    @DeleteMapping("/me")
    public ResponseEntity<String> deleteAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();

        try {
            userService.deleteUserById(currentUser.getId());
            return ResponseEntity.ok("Votre compte à été supprimé avec succès");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    "Erreur lors de la suppression du compte"
            );
        }
    }

}
