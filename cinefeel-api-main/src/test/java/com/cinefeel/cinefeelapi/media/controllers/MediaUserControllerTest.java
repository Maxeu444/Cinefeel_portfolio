package com.cinefeel.cinefeelapi.media.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

import com.cinefeel.cinefeelapi.media.dtos.MediaUserRequestDto;
import com.cinefeel.cinefeelapi.media.dtos.MediaUserResponseDto;
import com.cinefeel.cinefeelapi.media.services.MediaUserService;
import com.fasterxml.jackson.databind.ObjectMapper;

@ExtendWith(MockitoExtension.class)
class MediaUserControllerTest {

    @Mock
    private MediaUserService mediaUserService;

    @InjectMocks
    private MediaUserController mediaUserController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(mediaUserController).build();
        objectMapper = new ObjectMapper();
    }

    @Test
    void testGetAllUserMedia_Success() throws Exception {
        // Given
        Integer userId = 1;
        MediaUserResponseDto responseDto1 = new MediaUserResponseDto();
        responseDto1.setMediaId(1);
        responseDto1.setTitle("Test Movie 1");
        responseDto1.setPoster("poster1.jpg");
        responseDto1.setIsFavorite(true);
        responseDto1.setStatusId(1);
        responseDto1.setTmdbId(12345);
        responseDto1.setMediaType("movie");

        MediaUserResponseDto responseDto2 = new MediaUserResponseDto();
        responseDto2.setMediaId(2);
        responseDto2.setTitle("Test Movie 2");
        responseDto2.setPoster("poster2.jpg");
        responseDto2.setIsFavorite(false);
        responseDto2.setStatusId(2);
        responseDto2.setTmdbId(67890);
        responseDto2.setMediaType("tv");

        List<MediaUserResponseDto> expectedResponse = Arrays.asList(responseDto1, responseDto2);

        when(mediaUserService.getUserMedias(userId)).thenReturn(expectedResponse);

        // When & Then
        mockMvc.perform(get("/media-user/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].mediaId").value(1))
                .andExpect(jsonPath("$[0].title").value("Test Movie 1"))
                .andExpect(jsonPath("$[0].poster").value("poster1.jpg"))
                .andExpect(jsonPath("$[0].isFavorite").value(true))
                .andExpect(jsonPath("$[0].statusId").value(1))
                .andExpect(jsonPath("$[0].tmdbId").value(12345))
                .andExpect(jsonPath("$[0].mediaType").value("movie"))
                .andExpect(jsonPath("$[1].mediaId").value(2))
                .andExpect(jsonPath("$[1].title").value("Test Movie 2"))
                .andExpect(jsonPath("$[1].isFavorite").value(false));

        verify(mediaUserService, times(1)).getUserMedias(userId);
    }

    @Test
    void testGetAllUserMedia_EmptyList() throws Exception {
        // Given
        Integer userId = 1;
        List<MediaUserResponseDto> expectedResponse = Arrays.asList();

        when(mediaUserService.getUserMedias(userId)).thenReturn(expectedResponse);

        // When & Then
        mockMvc.perform(get("/media-user/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(mediaUserService, times(1)).getUserMedias(userId);
    }
    
    @Test
    void testAddOrUpdateMedia_Success() throws Exception {
        // Given
        Integer userId = 1;
        MediaUserRequestDto requestDto = new MediaUserRequestDto();
        requestDto.setMediaId(1);
        requestDto.setTitle("Test Movie");
        requestDto.setPoster("poster.jpg");
        requestDto.setIsFavorite(true);
        requestDto.setStatusId(1);
        requestDto.setTmdbId(12345);
        requestDto.setMediaType("movie");

        doNothing().when(mediaUserService).addOrUpdateMediaForUser(anyInt(), any(MediaUserRequestDto.class));

        // When & Then
        mockMvc.perform(post("/media-user/{userId}", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk());

        verify(mediaUserService, times(1)).addOrUpdateMediaForUser(eq(userId), any(MediaUserRequestDto.class));
    }

    @Test
    void testAddOrUpdateMedia_WithNullValues() throws Exception {
        // Given
        Integer userId = 1;
        MediaUserRequestDto requestDto = new MediaUserRequestDto();
        requestDto.setMediaId(1);
        requestDto.setTitle("Test Movie");
        requestDto.setPoster("poster.jpg");
        requestDto.setIsFavorite(null);
        requestDto.setStatusId(null);
        requestDto.setTmdbId(12345);
        requestDto.setMediaType("movie");

        doNothing().when(mediaUserService).addOrUpdateMediaForUser(anyInt(), any(MediaUserRequestDto.class));        // When & Then
        mockMvc.perform(post("/media-user/{userId}", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk());

        verify(mediaUserService, times(1)).addOrUpdateMediaForUser(eq(userId), any(MediaUserRequestDto.class));
    }

    @Test
    void testDeleteUserMedia_Success() throws Exception {
        // Given
        Integer userId = 1;
        Integer mediaId = 1;

        doNothing().when(mediaUserService).deleteUserMedia(userId, mediaId);

        // When & Then
        mockMvc.perform(delete("/media-user/{userId}/{mediaId}", userId, mediaId))
                .andExpect(status().isNoContent());

        verify(mediaUserService, times(1)).deleteUserMedia(userId, mediaId);
    }

    @Test
    void testDeleteFavorite_Success() throws Exception {
        // Given
        Integer userId = 1;
        Integer mediaId = 1;

        doNothing().when(mediaUserService).deleteUserFavorite(userId, mediaId);

        // When & Then
        mockMvc.perform(delete("/media-user/favorite/{userId}/{mediaId}", userId, mediaId))
                .andExpect(status().isNoContent());

        verify(mediaUserService, times(1)).deleteUserFavorite(userId, mediaId);
    }

    @Test
    void testDeleteWatchlist_Success() throws Exception {
        // Given
        Integer userId = 1;
        Integer mediaId = 1;

        doNothing().when(mediaUserService).deleteUserWatchlist(userId, mediaId);

        // When & Then
        mockMvc.perform(delete("/media-user/watchlist/{userId}/{mediaId}", userId, mediaId))
                .andExpect(status().isNoContent());

        verify(mediaUserService, times(1)).deleteUserWatchlist(userId, mediaId);
    }

    @Test
    void testAddOrUpdateMedia_InvalidJson() throws Exception {
        // Given
        Integer userId = 1;
        String invalidJson = "{ invalid json }";

        // When & Then
        mockMvc.perform(post("/media-user/{userId}", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(mediaUserService, times(0)).addOrUpdateMediaForUser(anyInt(), any(MediaUserRequestDto.class));
    }

    @Test
    void testGetAllUserMedia_InvalidUserId() throws Exception {
        // Given
        String invalidUserId = "invalid";

        // When & Then
        mockMvc.perform(get("/media-user/{userId}", invalidUserId))
                .andExpect(status().isBadRequest());

        verify(mediaUserService, times(0)).getUserMedias(anyInt());
    }

    @Test
    void testDeleteUserMedia_InvalidUserIdOrMediaId() throws Exception {
        // Given
        String invalidUserId = "invalid";
        String invalidMediaId = "invalid";

        // When & Then
        mockMvc.perform(delete("/media-user/{userId}/{mediaId}", invalidUserId, invalidMediaId))
                .andExpect(status().isBadRequest());

        verify(mediaUserService, times(0)).deleteUserMedia(anyInt(), anyInt());
    }

    @Test
    void testDeleteFavorite_InvalidUserIdOrMediaId() throws Exception {
        // Given
        String invalidUserId = "invalid";
        String invalidMediaId = "invalid";

        // When & Then
        mockMvc.perform(delete("/media-user/favorite/{userId}/{mediaId}", invalidUserId, invalidMediaId))
                .andExpect(status().isBadRequest());

        verify(mediaUserService, times(0)).deleteUserFavorite(anyInt(), anyInt());
    }

    @Test
    void testDeleteWatchlist_InvalidUserIdOrMediaId() throws Exception {
        // Given
        String invalidUserId = "invalid";
        String invalidMediaId = "invalid";

        // When & Then
        mockMvc.perform(delete("/media-user/watchlist/{userId}/{mediaId}", invalidUserId, invalidMediaId))
                .andExpect(status().isBadRequest());

        verify(mediaUserService, times(0)).deleteUserWatchlist(anyInt(), anyInt());
    }
}
