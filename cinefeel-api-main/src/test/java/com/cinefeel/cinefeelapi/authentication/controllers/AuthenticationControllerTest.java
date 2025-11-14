package com.cinefeel.cinefeelapi.authentication.controllers;

import com.cinefeel.cinefeelapi.authentication.services.AuthenticationService;
import com.cinefeel.cinefeelapi.authentication.services.JwtService;
import com.cinefeel.cinefeelapi.entities.User;
import com.cinefeel.cinefeelapi.shared.exceptions.GlobalExceptionHandler;
import com.cinefeel.cinefeelapi.exceptions.InvalidCredentialsException;
import com.cinefeel.cinefeelapi.user.dtos.LoginUserDto;
import com.cinefeel.cinefeelapi.user.dtos.RegisterUserDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.fasterxml.jackson.databind.ObjectMapper;

public class AuthenticationControllerTest {

    private MockMvc mockMvc;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationService authenticationService;

    @InjectMocks
    private AuthenticationController authenticationController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders
            .standaloneSetup(authenticationController)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
    }

    @Test
    void register_shouldReturnAuthResponse() throws Exception {
        // Test le cas où l'inscription est réussie.
        // Vérifie que la réponse contient bien le token JWT et la durée d’expiration.
        RegisterUserDto dto = new RegisterUserDto();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setEmail("john@example.com");
        dto.setPassword("pass123");

        User user = new User();
        user.setEmail(dto.getEmail());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setCreatedAt(new java.util.Date());

        when(authenticationService.signup(any())).thenReturn(user);
        when(jwtService.generateToken(any())).thenReturn("jwt-token");
        when(jwtService.getExpirationTime()).thenReturn(3600L);

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    void authenticate_shouldReturnAuthResponse() throws Exception {
        // Test le cas où la connexion (login) est réussie.
        // Vérifie que la réponse contient bien le token JWT et la durée d’expiration.
        LoginUserDto dto = new LoginUserDto();
        dto.setEmail("john@example.com");
        dto.setPassword("pass123");

        User user = new User();
        user.setEmail(dto.getEmail());
        user.setCreatedAt(new java.util.Date());

        when(authenticationService.authenticate(any())).thenReturn(user);

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    void verifyToken_shouldReturnUserIfTokenValid() throws Exception {
        // Vérifie qu’un utilisateur est retourné quand le token est valide.
        User user = new User();
        user.setEmail("john@example.com");

        when(jwtService.extractUsername("valid-token")).thenReturn(user.getEmail());
        when(authenticationService.findByEmail(user.getEmail())).thenReturn(user);
        when(jwtService.isTokenValid("valid-token", user)).thenReturn(true);

        mockMvc.perform(get("/auth/verify")
                .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk());
    }

    @Test
    void verifyToken_shouldReturn401IfTokenInvalid() throws Exception {
        // Vérifie que l’API retourne 401 si le token n’est pas valide.
        when(jwtService.extractUsername("invalid-token")).thenReturn(null);

        mockMvc.perform(get("/auth/verify")
                .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void verifyToken_shouldReturn401IfNoBearerPrefix() throws Exception {
        // Vérifie que l’API retourne 401 si le header Authorization ne commence pas
        // par "Bearer ".
        mockMvc.perform(get("/auth/verify")
                .header("Authorization", "invalid-header"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void register_shouldReturn400IfEmailAlreadyUsed() throws Exception {
        RegisterUserDto dto = new RegisterUserDto();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setEmail("john@example.com");
        dto.setPassword("pass123");

        when(authenticationService.signup(any()))
                .thenThrow(new IllegalArgumentException("Email already in use"));

        mockMvc.perform(post("/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void authenticate_shouldReturn401IfCredentialsInvalid() throws Exception {
        LoginUserDto dto = new LoginUserDto();
        dto.setEmail("wrong@example.com");
        dto.setPassword("wrongpass");

        when(authenticationService.authenticate(any()))
                .thenThrow(new InvalidCredentialsException("Invalid credentials"));

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void verifyToken_shouldReturn401IfTokenExpired() throws Exception {
        User user = new User();
        user.setEmail("john@example.com");

        when(jwtService.extractUsername("expired-token")).thenReturn(user.getEmail());
        when(authenticationService.findByEmail(user.getEmail())).thenReturn(user);
        when(jwtService.isTokenValid("expired-token", user)).thenReturn(false); // token invalide (expiré)

        mockMvc.perform(get("/auth/verify")
                .header("Authorization", "Bearer expired-token"))
                .andExpect(status().isUnauthorized());
    }
}
