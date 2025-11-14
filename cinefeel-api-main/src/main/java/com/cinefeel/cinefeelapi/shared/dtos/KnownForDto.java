package com.cinefeel.cinefeelapi.shared.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

@Getter@Setter
public class KnownForDto {

    private int id;

    @JsonProperty("vote_average")
    private double vote_average;

    @JsonProperty("poster_path")
    private String poster_path;

    private String title;

    private String name;

    @JsonProperty("media_type")
    private String media_type;

}
