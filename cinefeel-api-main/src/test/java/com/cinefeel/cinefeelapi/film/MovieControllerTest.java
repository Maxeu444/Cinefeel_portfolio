package com.cinefeel.cinefeelapi.film;

import com.cinefeel.cinefeelapi.film.controllers.MovieController;
import com.cinefeel.cinefeelapi.film.dtos.MovieDto;
import com.cinefeel.cinefeelapi.film.dtos.TmdbResponseDto;
import com.cinefeel.cinefeelapi.film.services.MovieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class MovieControllerTest {

    private MockMvc mockMvc;

    @Mock
    private MovieService movieService;

    @InjectMocks
    private MovieController movieController;

    @BeforeEach
    void setUp() {
        // Initialise les mocks et le contrôleur
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(movieController).build();
    }

    @Test
    void getFeaturedMovies_shouldReturnResponse() throws Exception {
        // Vérifie que l'appel à l'endpoint des films populaires renvoie bien une
        // réponse 200 avec du contenu
        when(movieService.getFeaturedMovies(anyInt())).thenReturn("fake-response");

        mockMvc.perform(get("/api/tmdb/movies?page=1"))
                .andExpect(status().isOk())
                .andExpect(content().string("fake-response"));
    }

    @Test
    void searchMovies_shouldReturnResponse() throws Exception {
        // Vérifie que la recherche de films par mot-clé fonctionne correctement
        when(movieService.searchMovies(anyInt(), anyString())).thenReturn("search-result");

        mockMvc.perform(get("/api/tmdb/movies/search")
                .param("page", "1")
                .param("searchString", "Inception"))
                .andExpect(status().isOk())
                .andExpect(content().string("search-result"));
    }

    @Test
    void searchFilteredMovies_shouldReturnResponse() throws Exception {
        // Vérifie que la recherche filtrée renvoie une réponse correcte
        when(movieService.searchFilteredMovies(anyInt(), any(), any(), any(), any())).thenReturn("filtered-result");

        mockMvc.perform(get("/api/tmdb/movies/filtered")
                .param("page", "1")
                .param("rating", "7.5"))
                .andExpect(status().isOk())
                .andExpect(content().string("filtered-result"));
    }

    @Test
    void searchRandomFilteredMovies_shouldReturnResponse() throws Exception {
        // Vérifie que la recherche aléatoire renvoie une réponse valide
        TmdbResponseDto mockDto = new TmdbResponseDto();
        when(movieService.searchRandomFilteredMovies(anyInt(), any(), any(), any(), any()))
                .thenReturn(mockDto);

        mockMvc.perform(get("/api/tmdb/movies/random-filtered")
                .param("page", "1")
                .param("sortBy", "popularity.desc"))
                .andExpect(status().isOk());
    }

    @Test
    void getMovieProviders_shouldReturnResponse() throws Exception {
        // Vérifie que la récupération des providers d’un film fonctionne
        when(movieService.getMovieProviders(anyInt())).thenReturn("providers-result");

        mockMvc.perform(get("/api/tmdb/movies/123/providers"))
                .andExpect(status().isOk())
                .andExpect(content().string("providers-result"));
    }

    @Test
    void getMovieDetails_shouldReturnMovieDto() throws Exception {
        // Vérifie que les détails d’un film sont bien retournés
        MovieDto mockDto = new MovieDto();
        when(movieService.getMovieDetails(anyInt())).thenReturn(mockDto);

        mockMvc.perform(get("/api/tmdb/movie-123"))
                .andExpect(status().isOk());
    }
}
