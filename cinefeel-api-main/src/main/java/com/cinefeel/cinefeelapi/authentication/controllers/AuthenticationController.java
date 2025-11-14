package com.cinefeel.cinefeelapi.authentication.controllers;

import com.cinefeel.cinefeelapi.authentication.dto.AuthResponse;
import com.cinefeel.cinefeelapi.authentication.services.AuthenticationService;
import com.cinefeel.cinefeelapi.authentication.services.JwtService;
import com.cinefeel.cinefeelapi.entities.User;
import com.cinefeel.cinefeelapi.user.dtos.LoginUserDto;
import com.cinefeel.cinefeelapi.user.dtos.RegisterUserDto;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/auth")
@RestController
public class AuthenticationController {

    private final JwtService jwtService;

    private final AuthenticationService authenticationService;

    public AuthenticationController(JwtService jwtService, AuthenticationService authenticationService) {
        this.jwtService = jwtService;
        this.authenticationService = authenticationService;
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterUserDto registerUserDto,
                                                HttpServletResponse response) {
        User registeredUser = authenticationService.signup(registerUserDto);

        String jwtToken = jwtService.generateToken(registeredUser);

        Cookie cookie = new Cookie("jwt", jwtToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge((int) (jwtService.getExpirationTime() / 1000));

        response.addCookie(cookie);

        AuthResponse loginReponse = new AuthResponse()
                .setUser(registeredUser);

        return ResponseEntity.ok(loginReponse);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> authenticate(@RequestBody LoginUserDto loginUserDto,
                                                    HttpServletResponse response) {
        User authenticatedUser = authenticationService.authenticate(loginUserDto);
        String jwtToken = jwtService.generateToken(authenticatedUser);

        Cookie cookie = new Cookie("jwt", jwtToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge((int) (jwtService.getExpirationTime() / 1000));
        response.addCookie(cookie);

        AuthResponse loginReponse = new AuthResponse()
                .setUser(authenticatedUser);

        return ResponseEntity.ok(loginReponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("jwt", "");
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/verify")
    public ResponseEntity<User> verifyToken(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).build();
        }

        String token = authHeader.substring(7);

        String userEmail = jwtService.extractUsername(token);

        if (userEmail == null) {
            return ResponseEntity.status(401).build();
        }

        User user = authenticationService.findByEmail(userEmail);

        if (!jwtService.isTokenValid(token, user)) {
            return ResponseEntity.status(401).build();
        }

        return ResponseEntity.ok(user);
    }


}
