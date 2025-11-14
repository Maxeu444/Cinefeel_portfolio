package com.cinefeel.cinefeelapi.media.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cinefeel.cinefeelapi.media.dtos.MediaUserRequestDto;
import com.cinefeel.cinefeelapi.media.dtos.MediaUserResponseDto;
import com.cinefeel.cinefeelapi.media.services.MediaUserService;

@RestController
@RequestMapping("/media-user")
public class MediaUserController {

    @Autowired
    MediaUserService mediaUserService;

    @GetMapping("/{userId}")
    public List<MediaUserResponseDto> getAllUserMedia(@PathVariable Integer userId) {
        return mediaUserService.getUserMedias(userId);
    }

    @PostMapping("/{userId}")
    public ResponseEntity<Void> addOrUpdateMedia(
            @PathVariable Integer userId,
            @RequestBody MediaUserRequestDto dto
    ) {
        mediaUserService.addOrUpdateMediaForUser(userId, dto);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{userId}/{mediaId}")
    public ResponseEntity<Void> deleteUserMedia(
            @PathVariable Integer userId,
            @PathVariable Integer mediaId
    ) {
        mediaUserService.deleteUserMedia(userId, mediaId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/favorite/{userId}/{mediaId}")
    public ResponseEntity<Void> deleteFavorite(
            @PathVariable Integer userId,
            @PathVariable Integer mediaId
    ) {
        mediaUserService.deleteUserFavorite(userId, mediaId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/watchlist/{userId}/{mediaId}")
    public ResponseEntity<Void> deleteWatchlist(
            @PathVariable Integer userId,
            @PathVariable Integer mediaId
    ) {
        mediaUserService.deleteUserWatchlist(userId, mediaId);
        return ResponseEntity.noContent().build();
    }

}
