package com.cinefeel.cinefeelapi.acteur.dtos;

import java.util.List;

import com.cinefeel.cinefeelapi.shared.dtos.KnownForDto;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

@Getter@Setter
public class ActorDto {

    private int id;

    @JsonProperty("imdb_id")
    private String imdbId;

    private String name;

    @JsonProperty("profile_path")
    private String profilePath;

    @JsonProperty("also_known_as")
    private List<String> alsoKnownAs;

    @JsonProperty("known_for_department")
    private String knownForDepartment;

    private String biography;

    private String birthday;

    private String deathday;

    @JsonProperty("place_of_birth")
    private String placeOfBirth;

    private List<ActorImageDto> images;

    private List<KnownForDto> knownFor;
}
