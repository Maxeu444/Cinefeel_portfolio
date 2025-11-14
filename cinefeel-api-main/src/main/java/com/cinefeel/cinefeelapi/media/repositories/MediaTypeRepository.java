package com.cinefeel.cinefeelapi.media.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cinefeel.cinefeelapi.entities.MediaType;

@Repository
public interface MediaTypeRepository extends JpaRepository<MediaType, Integer> {
    Optional<MediaType> findByTitle(String mediaType);
}
