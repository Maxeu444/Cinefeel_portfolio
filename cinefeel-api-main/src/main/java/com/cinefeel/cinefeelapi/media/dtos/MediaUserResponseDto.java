package com.cinefeel.cinefeelapi.media.dtos;

import com.cinefeel.cinefeelapi.entities.medias_user.MediaUser;

import lombok.Getter;
import lombok.Setter;

@Getter@Setter
public class MediaUserResponseDto {

    private Integer mediaId;
    private String title;
    private String poster;
    private Integer statusId;
    private Boolean isFavorite;
    private Integer tmdbId;
    private String mediaType;

    public MediaUserResponseDto() {
    }

    public MediaUserResponseDto(MediaUser mediaUser) {
        this.mediaId = mediaUser.getMedia().getId();
        this.title = mediaUser.getMedia().getTitle();
        this.poster = mediaUser.getMedia().getPoster();
        this.statusId = mediaUser.getStatus() != null ? mediaUser.getStatus().getId() : null;
        this.tmdbId = mediaUser.getMedia().getTmdbId();
        this.mediaType = mediaUser.getMedia().getType() != null
                ? mediaUser.getMedia().getType().getTitle()
                : null;
        this.isFavorite = mediaUser.getIsFavorite();
    }

    
}
