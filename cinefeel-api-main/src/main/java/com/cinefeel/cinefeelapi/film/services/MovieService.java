package com.cinefeel.cinefeelapi.film.services;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.cinefeel.cinefeelapi.film.dtos.MovieDto;
import com.cinefeel.cinefeelapi.film.dtos.TmdbResponseDto;

@Service
public class MovieService {

    @Value("${tmdb.api.key}")
    private String API_KEY;

    @Value("${tmdb.base.url}")
    private String BASE_URL;

    // récupération des films à l'affiche
    public String getFeaturedMovies(Number page) {
        String url = BASE_URL + "/movie/popular?include_adult=false&page=" + page + "&language=fr-FR" + "&api_key="
                + API_KEY;

        RestTemplate restTemplate = new RestTemplate();
        return restTemplate.getForObject(url, String.class);
    }

    // recherche de films par nom
    public String searchMovies(Number page, String searchString) {
        try {
            String encodedQuery = URLEncoder.encode(searchString, StandardCharsets.UTF_8.toString());
            String url = BASE_URL + "/search/movie?include_adult=false&page=" + page
                    + "&query=" + encodedQuery + "&language=fr-FR&api_key=" + API_KEY;

            RestTemplate restTemplate = new RestTemplate();
            return restTemplate.getForObject(url, String.class);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l'encodage de la requête", e);
        }
    }

    // recherche de films avec des flitres
    public String searchFilteredMovies(int page, String genres, String countryCode, Integer year, Double minRating) {
        try {
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/discover/movie?")
                    .queryParam("include_adult", "false")
                    .queryParam("page", page)
                    .queryParam("language", "fr-FR")
                    .queryParam("api_key", API_KEY);

            if (genres != null) {
                builder.queryParam("with_genres", genres);
            }
            if (countryCode != null) {
                builder.queryParam("with_original_language", countryCode);
            }
            if (year != null) {
                builder.queryParam("primary_release_year", year);
            }
            if (minRating != null) {
                builder.queryParam("vote_average.gte", minRating);
            }

            RestTemplate restTemplate = new RestTemplate();
            return restTemplate.getForObject(builder.toUriString(), String.class);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recherche filtrée", e);
        }
    }

    private String getGenresForMood(String mood) {
        return switch (mood.toLowerCase()) {
            case "sad" -> "35"; // Comédie
            case "friends" -> "28"; // Action
            case "nostalgic" -> null; // Pas de genre
            case "angry" -> "28,53"; // Action, Thriller
            case "romantic" -> "10749"; // Romance
            case "tired" -> "16"; // Animation
            case "introspection" -> "99,18"; // Documentaire, Drame
            case "family" -> "10751"; // Famille
            case "fear" -> "27"; // Horreur
            case "adventure" -> "12"; // Aventure
            case "reflexion" -> "28,12"; // Action, Aventure
            case "music" -> "10402"; // Musique
            case "mystery" -> "9648"; // Mystère
            default -> null;
        };
    }

    public TmdbResponseDto searchRandomFilteredMovies(
            int page, Double voteAverageGte,
            Double voteAverageLte, String sortBy, String mood) {
        try {
            UriComponentsBuilder builder = UriComponentsBuilder
                    .fromHttpUrl(BASE_URL + "/discover/movie")
                    .queryParam("include_adult", "false")
                    .queryParam("page", page)
                    .queryParam("language", "fr-FR")
                    .queryParam("api_key", API_KEY);
            builder.queryParam("vote_count.gte", 300);
            builder.queryParam("sort_by", "popularity.desc");

            if (voteAverageGte != null) {
                builder.queryParam("vote_average.gte", voteAverageGte);
            }

            if (voteAverageLte != null) {
                builder.queryParam("vote_average.lte", voteAverageLte);
            }

            if (sortBy != null && !sortBy.isEmpty()) {
                builder.queryParam("sort_by", sortBy);
            }

            // Traitement spécifique des humeurs
            if (mood != null) {
                String moodGenres = getGenresForMood(mood);

                builder.queryParam("with_genres", moodGenres);

                if ("nostalgic".equalsIgnoreCase(mood)) {
                    builder.queryParam("primary_release_date.gte", "1975-01-01")
                            .queryParam("primary_release_date.lte", "2000-12-31");
                }
            }

            RestTemplate restTemplate = new RestTemplate();
            return restTemplate.getForObject(builder.toUriString(), TmdbResponseDto.class);

        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recherche aléatoire filtrée", e);
        }
    }

    // récupération des providers pour les films
    public String getMovieProviders(int movieId) {
        String url = BASE_URL + "/movie/" + movieId + "/watch/providers?api_key=" + API_KEY;
        RestTemplate restTemplate = new RestTemplate();
        return restTemplate.getForObject(url, String.class);
    }

    // récupération des détails d'un film
    public MovieDto getMovieDetails(int movieId) {
        String url = BASE_URL + "/movie/" + movieId + "?api_key=" + API_KEY
                + "&language=fr-FR&append_to_response=videos,credits";
        try {
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<MovieDto> response = restTemplate.exchange(url, HttpMethod.GET, null, MovieDto.class);
            return response.getBody();
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            throw new RuntimeException("Erreur lors de la récupération des données de TMDB", e);
        }
    }
}
