package com.cinefeel.cinefeelapi.media.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter@Setter
public class MediaUserRequestDto {
  private Integer mediaId;
  private Integer statusId;
  private Boolean isFavorite;
  private String mediaType;
  private String title;
  private String poster;
  private Integer tmdbId;
  
}
