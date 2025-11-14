package com.cinefeel.cinefeelapi.streaming.services;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;

@Service // Indique que cette classe est un service Spring géré par le conteneur
public class StreamingService {

    // Valeurs injectées depuis application.properties ou application.yml
    @Value("${tmdb.base.url}")
    private String baseUrl;

    @Value("${tmdb.access.token}")
    private String accessToken;

    @Value("${tmdb.api.key}")
    private String apiKey;

    // Utilisé pour faire des requêtes HTTP
    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Méthode principale pour récupérer les plateformes de streaming
     * disponibles en France pour un film ou une série donné(e), selon l'ID TMDB
     * et le type ("movie" ou "tv").
     *
     * @param mediaId ID TMDB de l'œuvre
     * @param mediaType Type de média : "movie" ou "tv"
     * @param title Titre du média pour générer des liens directs
     * @return Liste de plateformes avec logo, nom et lien de redirection
     */
    public List<Map<String, String>> getStreamingPlatforms(int mediaId, String mediaType, String title) {
        // URL de l’API TMDB pour les plateformes de streaming
        String url = baseUrl + "/" + mediaType + "/" + mediaId + "/watch/providers?api_key=" + apiKey;

        // Préparation des en-têtes HTTP
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            // Envoi de la requête HTTP vers l’API TMDB
            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    JsonNode.class
            );

            // Extraction des plateformes "flatrate" en France
            JsonNode flatrate = response.getBody().path("results").path("FR").path("flatrate");

            List<Map<String, String>> platforms = new ArrayList<>();
            Set<String> addedProviders = new HashSet<>(); // Garde trace des fournisseurs déjà traités

            // Vérifie que le tableau de plateformes est bien présent
            if (flatrate != null && flatrate.isArray()) {
                for (JsonNode provider : flatrate) {
                    String rawName = provider.path("provider_name").asText(); // ex: "Netflix"
                    String name = rawName.trim().toLowerCase();

                    // Ignore les fournisseurs redondants
                    if (isRedundantProvider(name, addedProviders)) {
                        continue;
                    }

                    // Récupère l’URL du logo et construit le lien de recherche
                    String logoPath = provider.path("logo_path").asText();
                    String logoUrl = "https://image.tmdb.org/t/p/w92" + logoPath;
                    String link = getDirectSearchUrl(name, title);

                    // Crée la map d’une plateforme (nom, logo, url)
                    Map<String, String> platform = new HashMap<>();
                    platform.put("name", rawName);
                    platform.put("logo", logoUrl);
                    platform.put("url", link != null ? link : "");

                    platforms.add(platform);
                    addedProviders.add(name); // Marque ce fournisseur comme traité
                }
            }

            return platforms;

        } catch (Exception e) {
            // En cas d’erreur (ex: TMDB KO), log l’erreur et retourne une liste vide
            System.err.println("Erreur TMDB: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Vérifie si un fournisseur est redondant ou non pertinent.
     *
     * @param name Nom du fournisseur
     * @param alreadyAdded Fournisseurs déjà ajoutés
     * @return true si le fournisseur doit être ignoré
     */
    private boolean isRedundantProvider(String name, Set<String> alreadyAdded) {
        String lowerName = name.toLowerCase();

        // Ignore les partenaires ou labels inutiles
        if (lowerName.contains("channel") || lowerName.contains("originals") || lowerName.contains("extra")) {
            return true;
        }

        // Filtre les variantes peu utiles
        if ((lowerName.contains("netflix") && lowerName.contains("ads"))
                || (lowerName.contains("max") && lowerName.contains("premiere"))
                || (lowerName.contains("max") && lowerName.contains("series"))) {
            return true;
        }

        // Supprime Canal+ si Max est déjà présent (évite doublons Warner/HBO)
        if (lowerName.contains("canal")
                && alreadyAdded.stream().anyMatch(n -> n.toLowerCase().contains("max"))) {
            return true;
        }

        // Supprime les extensions Amazon (mais garde "Amazon Prime Video")
        if (lowerName.contains("amazon") && !lowerName.contains("prime") && !lowerName.contains("video")) {
            return true;
        }

        return false; // Sinon, conserve ce fournisseur
    }

    /**
     * Construit un lien de recherche direct vers la plateforme de streaming.
     *
     * @param name Nom de la plateforme
     * @param title Titre de l’œuvre
     * @return URL vers la page de recherche
     */
    private String getDirectSearchUrl(String name, String title) {
        String encoded = URLEncoder.encode(title, StandardCharsets.UTF_8); // Encode proprement le titre

        return switch (name.toLowerCase()) {
            case "netflix" ->
                "https://www.netflix.com/search?q=" + encoded;
            case "disney plus" ->
                "https://www.disneyplus.com/";
            case "amazon prime video" ->
                "https://www.amazon.fr/s?k=" + encoded + "&i=instant-video";
            case "apple tv" ->
                "https://tv.apple.com/search/" + encoded;
            case "canal+" ->
                "https://www.canalplus.com/recherche/" + encoded;
            case "youtube" ->
                "https://www.youtube.com/results?search_query=" + encoded;
            case "rakuten tv" ->
                "https://rakuten.tv/fr/search?query=" + encoded;
            case "max" ->
                "https://www.max.com/search?q=" + encoded;
            default ->
                null; // Si la plateforme n’est pas gérée
        };
    }
}
