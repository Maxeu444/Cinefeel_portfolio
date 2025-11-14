package com.cinefeel.cinefeelapi.serie.services;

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

import com.cinefeel.cinefeelapi.film.dtos.TmdbResponseDto;
import com.cinefeel.cinefeelapi.serie.dtos.SerieDto;

@Service
public class SerieService {

    @Value("${tmdb.api.key}")
    private String API_KEY;

    @Value("${tmdb.base.url}")
    private String BASE_URL;

    // récupération des séries à l'affiche
    public String getFeaturedSeries(Number page) {
        String url = BASE_URL + "/tv/popular?include_adult=false&page=" + page
                + "&sort_by=popularity.desc&language=fr-FR" + "&api_key=" + API_KEY;

        RestTemplate restTemplate = new RestTemplate();
        return restTemplate.getForObject(url, String.class);
    }

    // recherche de séries par nom
    public String searchSeries(Number page, String searchString) {
        try {
            String encodedQuery = URLEncoder.encode(searchString, StandardCharsets.UTF_8.toString());
            String url = BASE_URL + "/search/tv?include_adult=false&page=" + page
                    + "&query=" + encodedQuery + "&language=fr-FR&api_key=" + API_KEY;

            RestTemplate restTemplate = new RestTemplate();
            return restTemplate.getForObject(url, String.class);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l'encodage de la requête", e);
        }
    }

    // recherche de séries avec des filtres
    public String searchFilteredSeries(int page, String genres, String countryCode,
            Integer year, Double minRating) {
        try {
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/discover/tv")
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
                builder.queryParam("first_air_date_year", year);
            }
            if (minRating != null) {
                builder.queryParam("vote_average.gte", minRating);
            }

            String url = builder.build().toUriString();

            RestTemplate restTemplate = new RestTemplate();
            String response = restTemplate.getForObject(url, String.class);

            // Vérification basique de la réponse
            if (response == null || !response.contains("\"results\"")) {
                return "{\"page\":1,\"total_pages\":1,\"total_results\":0,\"results\":[]}";
            }

            return response;
        } catch (Exception e) {
            return "{\"page\":1,\"total_pages\":1,\"total_results\":0,\"results\":[],\"error\":\"" + e.getMessage()
                    + "\"}";
        }
    }

    private String getGenresForMood(String mood) {
        return switch (mood.toLowerCase()) {
            case "sad" -> "35"; // Comédie
            case "friends" -> "10759";
            case "nostalgic" -> null; // Pas de genre spécifique
            case "angry" -> "80"; // Crime
            case "romantic" -> "10749"; // Romance
            case "tired" -> "16"; // Animation
            case "introspection" -> "99,18"; // Documentaire, Drame
            case "family" -> "10751"; // Familial
            case "fear" -> "9648"; // Horreur
            case "adventure" -> "10759"; // Action & Adventure
            case "reflexion" -> "10759,10762"; // Action & Adventure, Kids
            case "music" -> "10764"; // Reality
            case "mystery" -> "10765"; // Mystère
            default -> null;
        };
    }

    // random sur les séries pour le carousel
    public TmdbResponseDto searchRandomFilteredSeries(Integer page, Double voteAverageGte,
            Double voteAverageLte,
            String sortBy, String mood) {
        try {
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/discover/tv")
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
            if (sortBy != null) {
                builder.queryParam("sort_by", sortBy);
            }

            // Traitement spécifique des humeurs
            if (mood != null) {
                String moodGenres = getGenresForMood(mood);

                builder.queryParam("with_genres", moodGenres);

                if ("nostalgic".equalsIgnoreCase(mood)) {
                    builder.queryParam("first_air_date.gte", "1975-01-01")
                            .queryParam("first_air_date.lte", "2000-12-31");
                }
            }

            RestTemplate restTemplate = new RestTemplate();

            return restTemplate.getForObject(builder.build().toUriString(), TmdbResponseDto.class);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la recherche aléatoire filtrée", e);
        }
    }

    // récupération des providers pour les séries
    public String getSerieProviders(int serieId) {
        try {
            String url = BASE_URL + "/tv/" + serieId + "/watch/providers?api_key=" + API_KEY;
            RestTemplate restTemplate = new RestTemplate();
            return restTemplate.getForObject(url, String.class);
        } catch (Exception e) {
            return "{\"results\":{}}";
        }
    }

    // récupération des détails d'une série
    public SerieDto getSerieDetails(int serieId) {
        String url = BASE_URL + "/tv/" + serieId + "?api_key=" + API_KEY
                + "&language=fr-FR&append_to_response=videos,credits";
        try {
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<SerieDto> response = restTemplate.exchange(url, HttpMethod.GET, null, SerieDto.class);
            return response.getBody();
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            throw new RuntimeException("Erreur lors de la récupération des données de TMDB", e);
        }
    }

}
