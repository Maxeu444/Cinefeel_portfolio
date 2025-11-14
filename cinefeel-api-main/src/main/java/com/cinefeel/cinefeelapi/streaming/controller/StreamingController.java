package com.cinefeel.cinefeelapi.streaming.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cinefeel.cinefeelapi.streaming.services.StreamingService;

@RestController // Indique que cette classe est un contrôleur REST
@RequestMapping("/api/streaming") // Préfixe toutes les routes de ce contrôleur avec /api/streaming
@CrossOrigin(origins = "*") // Autorise les appels CORS depuis n’importe quelle origine (utile pour accéder à l’API depuis le front)
public class StreamingController {

    private final StreamingService streamingService;

    // Constructeur pour injecter le service de streaming
    public StreamingController(StreamingService streamingService) {
        this.streamingService = streamingService;
    }

    /**
     * Endpoint pour récupérer les plateformes de streaming disponibles pour un
     * film ou une série donné(e), identifié(e) par son ID TMDB.
     *
     * Exemples : - /api/streaming/movie/550?title=Fight Club -
     * /api/streaming/tv/1399?title=Game of Thrones
     *
     * @param type "movie" ou "tv" (type de média)
     * @param id ID TMDB du film ou de la série
     * @param title Titre du média, utilisé pour créer les liens de redirection
     * @return Liste des plateformes de streaming pertinentes en France
     */
    @GetMapping("/{type}/{id}") // Route HTTP GET avec deux paramètres dynamiques : type et id
    public ResponseEntity<List<Map<String, String>>> getStreamingPlatforms(
            @PathVariable String type, // Récupère "movie" ou "tv" depuis l’URL
            @PathVariable Integer id, // Récupère l’ID TMDB du média
            @RequestParam String title // Récupère le titre (passé en query param)
    ) {
        // Vérifie que le type est bien "movie" ou "tv", sinon retourne une erreur 400
        if (!type.equalsIgnoreCase("movie") && !type.equalsIgnoreCase("tv")) {
            return ResponseEntity.badRequest().build();
        }

        // Appelle le service pour obtenir les plateformes et retourne la réponse avec HTTP 200
        List<Map<String, String>> platforms = streamingService.getStreamingPlatforms(id, type.toLowerCase(), title);
        return ResponseEntity.ok(platforms);
    }
}
