package com.cinefeel.cinefeelapi.media.initializer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.cinefeel.cinefeelapi.entities.MediaType;
import com.cinefeel.cinefeelapi.media.repositories.MediaTypeRepository;

import jakarta.annotation.PostConstruct;

@Component
public class MediaTypeInitializer {
  
  @Autowired
  private MediaTypeRepository mediaTypeRepository;

  @PostConstruct
  public void init() {
      insertIfMissing("movie");
      insertIfMissing("tv");
  }

  private void insertIfMissing(String title) {
      if (mediaTypeRepository.findByTitle(title).isEmpty()) {
          MediaType mediaType = new MediaType();
          mediaType.setTitle(title);
          mediaTypeRepository.save(mediaType);
      }
  }
}
