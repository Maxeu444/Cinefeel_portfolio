package com.cinefeel.cinefeelapi.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Table(name = "medias")
@Entity
@Getter@Setter
public class Media {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id_media", nullable = false)
    private Integer id;

    @Column(name = "title_media", nullable = false)
    private String title;

    @Column(name = "poster_media", nullable = true)
    private String poster;

    @Column(name = "TMDB_id", nullable = false)
    private Integer tmdbId;

    @ManyToOne
    @JoinColumn(name = "type_media", referencedColumnName = "id_type")
    private MediaType type;

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPoster() {
        return poster;
    }

    public void setPoster(String poster) {
        this.poster = poster;
    }

    public Integer getTmdbId() {
        return tmdbId;
    }

    public void setTmdbId(Integer tmdbId) {
        this.tmdbId = tmdbId;
    }

    public MediaType getType() {
        return type;
    }

    public void setType(MediaType type) {
        this.type = type;
    }
}
