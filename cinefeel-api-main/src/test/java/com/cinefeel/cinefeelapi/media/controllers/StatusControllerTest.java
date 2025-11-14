package com.cinefeel.cinefeelapi.media.controllers;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.cinefeel.cinefeelapi.entities.Status;
import com.cinefeel.cinefeelapi.media.dtos.StatusDto;
import com.cinefeel.cinefeelapi.media.services.StatusService;

@ExtendWith(MockitoExtension.class)
class StatusControllerTest {

    @Mock
    private StatusService statusService;

    @InjectMocks
    private StatusController statusController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(statusController).build();
    }

    @Test
    void testGetAllStatuses_Success() throws Exception {
        // Given
        Status status1Entity = new Status();
        status1Entity.setId(1);
        status1Entity.setTitle("À regarder");
        StatusDto status1 = new StatusDto(status1Entity);

        Status status2Entity = new Status();
        status2Entity.setId(2);
        status2Entity.setTitle("En cours");
        StatusDto status2 = new StatusDto(status2Entity);

        Status status3Entity = new Status();
        status3Entity.setId(3);
        status3Entity.setTitle("Terminé");
        StatusDto status3 = new StatusDto(status3Entity);

        List<StatusDto> expectedStatuses = Arrays.asList(status1, status2, status3);

        when(statusService.getAllStatuses()).thenReturn(expectedStatuses);

        // When & Then
        mockMvc.perform(get("/status"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("À regarder"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].title").value("En cours"))
                .andExpect(jsonPath("$[2].id").value(3))
                .andExpect(jsonPath("$[2].title").value("Terminé"));

        verify(statusService, times(1)).getAllStatuses();
    }

    @Test
    void testGetAllStatuses_EmptyList() throws Exception {
        // Given
        List<StatusDto> expectedStatuses = Arrays.asList();

        when(statusService.getAllStatuses()).thenReturn(expectedStatuses);

        // When & Then
        mockMvc.perform(get("/status"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(statusService, times(1)).getAllStatuses();
    }
}
