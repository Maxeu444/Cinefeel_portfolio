package com.cinefeel.cinefeelapi.media.dtos;

import com.cinefeel.cinefeelapi.entities.Status;

import lombok.Getter;
import lombok.Setter;

@Getter@Setter
public class StatusDto {
  private Integer id;
  private String title;

  public StatusDto(Status status) {
    this.id = status.getId();
    this.title = status.getTitle();
  }
  
}
