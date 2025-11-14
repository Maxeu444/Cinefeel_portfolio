package com.cinefeel.cinefeelapi.serie.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cinefeel.cinefeelapi.film.dtos.TmdbResponseDto;
import com.cinefeel.cinefeelapi.serie.dtos.SerieDto;
import com.cinefeel.cinefeelapi.serie.services.SerieService;

@RestController
@RequestMapping("/api/tmdb")
public class SerieController {

    @Autowired
    private SerieService serieService;

    @GetMapping("/series")
    public ResponseEntity<String> getFeaturedSeries(
            @RequestParam int page
    ) {
        String response = serieService.getFeaturedSeries(page);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/series/search")
    public ResponseEntity<String> searchSeries(
            @RequestParam int page,
            @RequestParam String searchString
    ) {
        String response = serieService.searchSeries(page, searchString);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/series/filtered")
    public ResponseEntity<String> searchFilteredSeries(
            @RequestParam int page,
            @RequestParam(required = false) String genres,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Double rating) {

        try {
            String response = serieService.searchFilteredSeries(page, genres, country, year, rating);

            if (response == null || response.isEmpty()) {
                return ResponseEntity.ok("{\"page\":1,\"total_pages\":1,\"total_results\":0,\"results\":[]}");
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body("{\"error\":\"Erreur serveur\",\"details\":\"" + e.getMessage() + "\"}");
        }
    }

    @GetMapping("/series/random-filtered")
    public ResponseEntity<TmdbResponseDto> searchRandomFilteredSeries(
            @RequestParam Integer page,
            @RequestParam(required = false) Double voteAverageGte,
            @RequestParam(required = false) Double voteAverageLte,
            @RequestParam String sortBy,
            @RequestParam(required = false) String mood) {

        try {
            TmdbResponseDto response = serieService.searchRandomFilteredSeries(page, voteAverageGte, voteAverageLte, sortBy, mood);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }

    @GetMapping("/series/{serieId}/providers")
    public ResponseEntity<String> getSerieProviders(@PathVariable int serieId) {
        try {
            String response = serieService.getSerieProviders(serieId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error fetching providers: " + e.getMessage());
        }
    }

    @GetMapping("serie-{id}")
    public ResponseEntity<SerieDto> getSerieDetails(@PathVariable int id) {
        SerieDto serieDto = serieService.getSerieDetails(id);
        return ResponseEntity.ok(serieDto);
    }
}
