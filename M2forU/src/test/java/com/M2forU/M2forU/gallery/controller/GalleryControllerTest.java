package com.M2forU.M2forU.gallery.controller;

import com.M2forU.M2forU.gallery.dto.GalleryResponse;
import com.M2forU.M2forU.gallery.service.GalleryService;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class GalleryControllerTest {

    private MockMvc mockMvc;

    @Mock
    private GalleryService galleryService;

    @InjectMocks
    private GalleryController galleryController;

    private final String USER_EMAIL = "user@example.com";
    private Principal mockPrincipal;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(galleryController).build();
        // Tylko tworzymy mocka, nie definiujemy tutaj jego zachowania (stubbing),
        // ponieważ nie każdy test go używa (np. getGallery).
        mockPrincipal = mock(Principal.class);
    }

    @Test
    void getGallery_Success() throws Exception {
        GalleryResponse response = GalleryResponse.builder()
                .status(HttpStatus.OK)
                .images(Collections.emptyList())
                .build();

        when(galleryService.getGallery(1L)).thenReturn(response);

        mockMvc.perform(get("/api/properties/1/gallery"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OK"));
    }

    @Test
    void uploadPhoto_Success() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.jpg", "image/jpeg", "content".getBytes()
        );

        APIResponseDto response = APIResponseDto.builder()
                .status(HttpStatus.CREATED)
                .message("Image uploaded successfully")
                .build();

        when(mockPrincipal.getName()).thenReturn(USER_EMAIL);
        when(galleryService.uploadImage(eq(1L), any(), eq(USER_EMAIL))).thenReturn(response);

        mockMvc.perform(multipart("/api/properties/1/gallery")
                        .file(file)
                        .principal(mockPrincipal))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Image uploaded successfully"));
    }

    @Test
    void deletePhoto_Success() throws Exception {
        APIResponseDto response = APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Image deleted successfully")
                .build();

        when(mockPrincipal.getName()).thenReturn(USER_EMAIL);
        when(galleryService.deleteImage(eq(100L), eq(USER_EMAIL))).thenReturn(response);

        mockMvc.perform(delete("/api/properties/gallery/100")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Image deleted successfully"));
    }
}