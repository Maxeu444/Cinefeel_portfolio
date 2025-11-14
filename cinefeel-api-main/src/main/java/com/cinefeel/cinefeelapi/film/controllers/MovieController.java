package com.cinefeel.cinefeelapi.film.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cinefeel.cinefeelapi.film.dtos.MovieDto;
import com.cinefeel.cinefeelapi.film.dtos.TmdbResponseDto;
import com.cinefeel.cinefeelapi.film.services.MovieService;

@RestController
@RequestMapping("/api/tmdb")
public class MovieController {

    @Autowired
    private MovieService movieService;

    @GetMapping("/movies")
    public ResponseEntity<String> getFeaturedMovies(
            @RequestParam int page
    ) {
        String response = movieService.getFeaturedMovies(page);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/movies/search")
    public ResponseEntity<String> searchMovies(
            @RequestParam int page,
            @RequestParam String searchString
    ) {
        String response = movieService.searchMovies(page, searchString);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/movies/filtered")
    public ResponseEntity<String> searchFilteredMovies(
            @RequestParam int page,
            @RequestParam(required = false) String genres,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Double rating
    ) {
        String response = movieService.searchFilteredMovies(page, genres, country, year, rating);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/movies/random-filtered")
    public ResponseEntity<TmdbResponseDto> searchRandomFilteredMovies(
            @RequestParam Integer page,
            @RequestParam(required = false) Double voteAverageGte,
            @RequestParam(required = false) Double voteAverageLte,
            @RequestParam String sortBy,
            @RequestParam(required = false) String mood) {

        try {
            TmdbResponseDto response = movieService.searchRandomFilteredMovies(page, voteAverageGte, voteAverageLte, sortBy, mood);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }

    @GetMapping("/movies/{movieId}/providers")
    public ResponseEntity<String> getMovieProviders(@PathVariable int movieId) {
        String response = movieService.getMovieProviders(movieId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("movie-{id}")
    public ResponseEntity<MovieDto> getMovieDetails(@PathVariable int id) {
        MovieDto movieDto = movieService.getMovieDetails(id);
        return ResponseEntity.ok(movieDto);
    }
}
