package com.cinefeel.cinefeelapi.acteur.services;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.cinefeel.cinefeelapi.acteur.dtos.ActorDto;
import com.cinefeel.cinefeelapi.acteur.wrappers.ActorImagesWrapper;
import com.cinefeel.cinefeelapi.shared.wrappers.KnownForWrapper;

@Service
public class ActorService {

    @Value("${tmdb.api.key}")
    private String API_KEY;

    @Value("${tmdb.base.url}")
    private String BASE_URL;

    // fonction pour récupérer les acteurs
    public String getFeaturedActors(Number page) {
        String url = BASE_URL + "/person/popular?page=" + page + "&language=fr-FR&api_key=" + API_KEY;
        RestTemplate restTemplate = new RestTemplate();
        return restTemplate.getForObject(url, String.class);
    }

    // fonction pour rechercher un acteur avec son nom
    public String searchActor(Number page, String searchString) {
        try {
            String encodedQuery = URLEncoder.encode(searchString, StandardCharsets.UTF_8.toString());
            String url = BASE_URL + "/search/person?include_adult=false&page=" + page
                    + "&query=" + encodedQuery + "&language=fr-FR&api_key=" + API_KEY;

            RestTemplate restTemplate = new RestTemplate();
            return restTemplate.getForObject(url, String.class);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l'encodage de la requête", e);
        }
    }

    // récupération des détails d'un acteur
    public ActorDto getActorDetails(int actorId) {
        RestTemplate restTemplate = new RestTemplate();

        String detailsUrl = BASE_URL + "/person/" + actorId + "?api_key=" + API_KEY + "&language=fr-FR";
        ActorDto actor = restTemplate.getForObject(detailsUrl, ActorDto.class);

        String imagesUrl = BASE_URL + "/person/" + actorId + "/images?api_key=" + API_KEY;
        ActorImagesWrapper imageWrapper = restTemplate.getForObject(imagesUrl, ActorImagesWrapper.class);
        if (imageWrapper != null && actor != null) {
            actor.setImages(imageWrapper.getProfiles());
        }

        String creditsUrl = BASE_URL + "/person/" + actorId + "/combined_credits?api_key=" + API_KEY
                + "&language=fr-FR";
        KnownForWrapper knownForWrapper = restTemplate.getForObject(creditsUrl, KnownForWrapper.class);
        if (knownForWrapper != null && actor != null) {
            actor.setKnownFor(knownForWrapper.getCast());
        }

        return actor;
    }
}
