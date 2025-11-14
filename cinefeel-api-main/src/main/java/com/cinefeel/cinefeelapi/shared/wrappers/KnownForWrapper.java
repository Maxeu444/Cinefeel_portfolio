package com.cinefeel.cinefeelapi.shared.wrappers;

import java.util.List;

import com.cinefeel.cinefeelapi.shared.dtos.KnownForDto;

public class KnownForWrapper {

    private List<KnownForDto> cast;

    public List<KnownForDto> getCast() {
        return cast;
    }

    public void setCast(List<KnownForDto> cast) {
        this.cast = cast;
    }
}
