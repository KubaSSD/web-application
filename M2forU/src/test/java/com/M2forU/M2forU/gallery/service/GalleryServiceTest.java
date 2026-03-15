package com.M2forU.M2forU.gallery.service;

import com.M2forU.M2forU.gallery.dto.GalleryResponse;
import com.M2forU.M2forU.gallery.model.Image;
import com.M2forU.M2forU.gallery.repository.ImageRepository;
import com.M2forU.M2forU.property.model.Property;
import com.M2forU.M2forU.property.repository.PropertyRepository;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import com.M2forU.M2forU.user.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GalleryServiceTest {

    @Mock
    private ImageRepository imageRepository;

    @Mock
    private PropertyRepository propertyRepository;

    @InjectMocks
    private GalleryService galleryService;

    @TempDir
    Path tempDir;

    private Property property;
    private User owner;
    private Image image;
    private final String OWNER_EMAIL = "owner@example.com";
    private final String OTHER_EMAIL = "other@example.com";

    @BeforeEach
    void setUp() {
        owner = new User();
        owner.setId(1L);
        owner.setEmail(OWNER_EMAIL);

        property = new Property();
        property.setId(10L);
        property.setOwner(owner);

        image = new Image();
        image.setId(100L);
        image.setUrl("/images/test.jpg");
        image.setProperty(property);

        ReflectionTestUtils.setField(galleryService, "uploadDir", tempDir.toString());
        galleryService.init();
    }

    @Test
    void uploadImage_Success() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.jpg", "image/jpeg", "content".getBytes()
        );

        when(propertyRepository.findById(10L)).thenReturn(Optional.of(property));
        when(imageRepository.findByPropertyId(10L)).thenReturn(Collections.emptyList());

        when(imageRepository.save(any(Image.class))).thenAnswer(invocation -> {
            Image savedImage = invocation.getArgument(0);
            savedImage.setId(100L);
            return savedImage;
        });

        APIResponseDto response = galleryService.uploadImage(10L, file, OWNER_EMAIL);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatus());
        assertEquals("Image uploaded successfully", response.getMessage());

        verify(propertyRepository).findById(10L);
        verify(imageRepository).save(any(Image.class));

        long fileCount = Files.list(tempDir).count();
        assertEquals(1, fileCount);
    }

    @Test
    void uploadImage_SecurityException_WhenNotOwner() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.jpg", "image/jpeg", "content".getBytes()
        );

        when(propertyRepository.findById(10L)).thenReturn(Optional.of(property));

        SecurityException exception = assertThrows(SecurityException.class, () ->
                galleryService.uploadImage(10L, file, OTHER_EMAIL)
        );

        assertEquals("Nie masz uprawnień do dodawania zdjęć do tej nieruchomości.", exception.getMessage());
        verify(imageRepository, never()).save(any(Image.class));
    }

    @Test
    void getGallery_Success() {
        when(imageRepository.findByPropertyId(10L)).thenReturn(Collections.singletonList(image));

        GalleryResponse response = galleryService.getGallery(10L);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatus());
        assertEquals(1, response.getImages().size());
        assertEquals(image.getUrl(), response.getImages().get(0).getUrl());
    }

    @Test
    void deleteImage_Success() throws IOException {
        Path filePath = tempDir.resolve("test.jpg");
        Files.createFile(filePath);

        when(imageRepository.findById(100L)).thenReturn(Optional.of(image));

        APIResponseDto response = galleryService.deleteImage(100L, OWNER_EMAIL);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatus());
        assertEquals("Image deleted successfully", response.getMessage());

        verify(imageRepository).delete(image);

        assertFalse(Files.exists(filePath));
    }

    @Test
    void deleteImage_SecurityException_WhenNotOwner() {
        when(imageRepository.findById(100L)).thenReturn(Optional.of(image));

        SecurityException exception = assertThrows(SecurityException.class, () ->
                galleryService.deleteImage(100L, OTHER_EMAIL)
        );

        assertEquals("Nie masz uprawnień do usunięcia tego zdjęcia.", exception.getMessage());
        verify(imageRepository, never()).delete(any(Image.class));
    }
}