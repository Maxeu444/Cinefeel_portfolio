package com.cinefeel.cinefeelapi.media.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.cinefeel.cinefeelapi.entities.Media;
import com.cinefeel.cinefeelapi.entities.MediaType;
import com.cinefeel.cinefeelapi.entities.Status;
import com.cinefeel.cinefeelapi.entities.User;
import com.cinefeel.cinefeelapi.entities.medias_user.MediaUser;
import com.cinefeel.cinefeelapi.entities.medias_user.MediaUserId;
import com.cinefeel.cinefeelapi.media.dtos.MediaUserRequestDto;
import com.cinefeel.cinefeelapi.media.dtos.MediaUserResponseDto;
import com.cinefeel.cinefeelapi.media.repositories.MediaRepository;
import com.cinefeel.cinefeelapi.media.repositories.MediaTypeRepository;
import com.cinefeel.cinefeelapi.media.repositories.MediaUserRepository;
import com.cinefeel.cinefeelapi.media.repositories.StatusRepository;
import com.cinefeel.cinefeelapi.user.repositories.UserRepository;

@Service
public class MediaUserService {

    private final MediaUserRepository mediaUserRepo;
    private final UserRepository userRepo;
    private final MediaRepository mediaRepo;
    private final MediaTypeRepository mediaTypeRepo;
    private final StatusRepository statusRepo;

    public MediaUserService(
            MediaUserRepository mediaUserRepo,
            UserRepository userRepo,
            MediaRepository mediaRepo,
            MediaTypeRepository mediaTypeRepo,
            StatusRepository statusRepo) {
        this.mediaUserRepo = mediaUserRepo;
        this.userRepo = userRepo;
        this.mediaRepo = mediaRepo;
        this.mediaTypeRepo = mediaTypeRepo;
        this.statusRepo = statusRepo;
    }

    public List<MediaUserResponseDto> getUserMedias(Integer userId) {
        return mediaUserRepo.findByUserId(userId)
                .stream()
                .map(MediaUserResponseDto::new)
                .collect(Collectors.toList());
    }

    private void cleanMediaUserIfNotFavoriteOrStatus(Integer userId, Integer mediaId) {
        MediaUserId id = new MediaUserId(userId, mediaId);
        mediaUserRepo.findById(id).ifPresent(mediaUser -> {
            if (Boolean.FALSE.equals(mediaUser.getIsFavorite()) && mediaUser.getStatus() == null) {
                mediaUserRepo.delete(mediaUser);
            }
        });
    }

    public void addOrUpdateMediaForUser(Integer userId, MediaUserRequestDto dto) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));

        Media media = mediaRepo.findByTmdbId(dto.getTmdbId()).orElseGet(() -> {
            MediaType mediaType = mediaTypeRepo.findByTitle(dto.getMediaType())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type de média inconnu"));

            Media newMedia = new Media();
            newMedia.setTitle(dto.getTitle());
            newMedia.setPoster(dto.getPoster());
            newMedia.setTmdbId(dto.getTmdbId());
            newMedia.setType(mediaType);
            return mediaRepo.save(newMedia);
        });

        MediaUserId id = new MediaUserId(userId, media.getId());
        MediaUser mediaUser = mediaUserRepo.findById(id)
                .orElse(new MediaUser(id, user, media, null, null));

        if (dto.getStatusId() != null) {
            Status status = statusRepo.findById(dto.getStatusId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Statut introuvable"));
            mediaUser.setStatus(status);
        }

        mediaUser.setIsFavorite(dto.getIsFavorite());

        mediaUserRepo.save(mediaUser);

        cleanMediaUserIfNotFavoriteOrStatus(userId, media.getId());
    }

    public void deleteUserMedia(Integer userId, Integer mediaId) {
        MediaUserId id = new MediaUserId(userId, mediaId);

        MediaUser mediaUser = mediaUserRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Média non trouvé pour cet utilisateur"));

        mediaUser.setIsFavorite(false);

        mediaUserRepo.save(mediaUser);

        cleanMediaUserIfNotFavoriteOrStatus(userId, mediaId);
    }

    public void deleteUserFavorite(Integer userId, Integer mediaId) {
        MediaUserId id = new MediaUserId(userId, mediaId);

        MediaUser mediaUser = mediaUserRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Média non trouvé pour cet utilisateur"));

        mediaUser.setIsFavorite(false);
        mediaUserRepo.save(mediaUser);

        cleanMediaUserIfNotFavoriteOrStatus(userId, mediaId);
    }

    public void deleteUserWatchlist(Integer userId, Integer mediaId) {
        MediaUserId id = new MediaUserId(userId, mediaId);

        MediaUser mediaUser = mediaUserRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Média non trouvé pour cet utilisateur"));

        mediaUser.setStatus(null);
        mediaUserRepo.save(mediaUser);

        cleanMediaUserIfNotFavoriteOrStatus(userId, mediaId);
    }
}
