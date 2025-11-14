package com.cinefeel.cinefeelapi.media.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cinefeel.cinefeelapi.entities.medias_user.MediaUser;
import com.cinefeel.cinefeelapi.entities.medias_user.MediaUserId;

public interface MediaUserRepository extends JpaRepository<MediaUser, MediaUserId> {

  @EntityGraph(attributePaths = {"media", "media.type", "status"})
  List<MediaUser> findByUserId(Integer userId);

  @Query("SELECT mu FROM MediaUser mu JOIN FETCH mu.media WHERE mu.user.id = :userId")
  List<MediaUser> findByUserIdWithMedia(@Param("userId") Integer userId);
}
