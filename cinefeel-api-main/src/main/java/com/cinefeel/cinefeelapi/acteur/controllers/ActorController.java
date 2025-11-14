package com.cinefeel.cinefeelapi.acteur.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cinefeel.cinefeelapi.acteur.dtos.ActorDto;
import com.cinefeel.cinefeelapi.acteur.services.ActorService;

@RestController
@RequestMapping("/api/tmdb")
public class ActorController {

    @Autowired
    public ActorService actorService;

    // récupération des acteurs
    @GetMapping("/actors")
    public ResponseEntity<String> getFeaturedActors(
            @RequestParam int page
    ) {
        String response = actorService.getFeaturedActors(page);
        return ResponseEntity.ok(response);
    }

    // recherche d'un acteur
    @GetMapping("/actors/search")
    public ResponseEntity<String> searchActor(
            @RequestParam int page,
            @RequestParam String searchString
    ) {
        String response = actorService.searchActor(page, searchString);
        return ResponseEntity.ok(response);
    }

    // détails d'un acteur
    @GetMapping("actor-{id}")
    public ResponseEntity<ActorDto> getActorDetails(@PathVariable int id) {
        ActorDto actorDto = actorService.getActorDetails(id);
        return ResponseEntity.ok(actorDto);
    }

}
