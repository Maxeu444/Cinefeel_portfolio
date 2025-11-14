package com.cinefeel.cinefeelapi.acteur.wrappers;

import java.util.List;

import com.cinefeel.cinefeelapi.acteur.dtos.ActorImageDto;

public class ActorImagesWrapper {

    private List<ActorImageDto> profiles;

    public List<ActorImageDto> getProfiles() {
        return profiles;
    }

    public void setProfiles(List<ActorImageDto> profiles) {
        this.profiles = profiles;
    }
}
