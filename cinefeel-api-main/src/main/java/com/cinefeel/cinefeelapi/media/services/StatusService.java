package com.cinefeel.cinefeelapi.media.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cinefeel.cinefeelapi.media.dtos.StatusDto;
import com.cinefeel.cinefeelapi.media.repositories.StatusRepository;

@Service
public class StatusService {

    @Autowired
    private StatusRepository statusRepo;

    public List<StatusDto> getAllStatuses() {
        return statusRepo.findAll()
                .stream()
                .map(StatusDto::new)
                .collect(Collectors.toList());
    }
}
