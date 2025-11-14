package com.cinefeel.cinefeelapi.serie.dtos;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter@Setter
public class SerieDto {

    private String name;
    private String backdrop_path;
    private String poster_path;
    private String first_air_date;
    private List<Genre> genres;
    private double vote_average;
    private int number_of_episodes;
    private int number_of_seasons;
    private String overview;
    private Videos videos;
    private Credits credits;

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
