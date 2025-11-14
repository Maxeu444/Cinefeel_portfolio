package com.cinefeel.cinefeelapi.film.dtos;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter@Setter
public class MovieDto {

    private String title;
    private String backdrop_path;
    private String poster_path;
    private String release_date;
    private int runtime;
    private int budget;
    private List<Genre> genres;
    private double vote_average;
    private String overview;
    private Videos videos;
    private Credits credits;


    // Classes internes
    @Getter@Setter
    public static class Credits {

        private List<Cast> cast;

    }

    @Getter@Setter
    public static class Cast {

        private int id;
        private String name;
        private String character;
        private String profile_path;

    }

    @Getter@Setter
    public static class Genre {

        private String name;
    
    }

    @Getter@Setter
    public static class Videos {

        private List<VideoResult> results;

    }

    @Getter@Setter
    public static class VideoResult {

        private String key;

    }
}
