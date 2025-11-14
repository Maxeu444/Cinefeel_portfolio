package com.cinefeel.cinefeelapi.entities.medias_user;

import java.io.Serializable;
import java.util.Objects;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter@Setter
public class MediaUserId implements Serializable {

    @Column(name = "id_user")
    private Integer userId;

    @Column(name = "id_media")
    private Integer mediaId;

    public MediaUserId() {
    }

    public MediaUserId(Integer userId, Integer mediaId) {
        this.userId = userId;
        this.mediaId = mediaId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MediaUserId)) {
            return false;
        }
        MediaUserId that = (MediaUserId) o;
        return Objects.equals(userId, that.userId)
                && Objects.equals(mediaId, that.mediaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, mediaId);
    }
}
