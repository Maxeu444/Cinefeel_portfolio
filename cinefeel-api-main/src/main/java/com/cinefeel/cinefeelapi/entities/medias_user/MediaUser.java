package com.cinefeel.cinefeelapi.entities.medias_user;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.cinefeel.cinefeelapi.entities.Media;
import com.cinefeel.cinefeelapi.entities.Status;
import com.cinefeel.cinefeelapi.entities.User;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Table(name = "media_user",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_user", "id_media"}))
@Entity
@Getter@Setter
public class MediaUser {

    @EmbeddedId
    private MediaUserId id;

    @ManyToOne
    @MapsId("userId")
    @JoinColumn(name = "id_user", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("mediaId")
    @JoinColumn(name = "id_media", nullable = false)
    private Media media;

    @ManyToOne
    @JoinColumn(name = "id_status", nullable = true)
    private Status status;

    @Column(name = "is_favorite")
    private Boolean isFavorite;

    public MediaUser() {
    }

    public MediaUser(MediaUserId id, User user, Media media, Status status, Boolean isFavorite) {
        this.id = new MediaUserId(user.getId(), media.getId());
        this.user = user;
        this.media = media;
        this.status = status;
        this.isFavorite = isFavorite;
    }
    
}
