package com.cinefeel.cinefeelapi.media.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cinefeel.cinefeelapi.entities.Media;

@Repository
public interface MediaRepository extends JpaRepository<Media, Integer> {
    Optional<Media> findByTmdbId(Integer tmdbId);
}
