package com.M2forU.M2forU.gallery.controller;

import com.M2forU.M2forU.gallery.dto.GalleryResponse;
import com.M2forU.M2forU.gallery.service.GalleryService;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.Principal;

/**
 * Kontroler REST API odpowiedzialny za zarządzanie multimediami (zdjęciami) przypisanymi do nieruchomości.
 *
 * Udostępnia interfejs do:
 * - Publicznego pobierania galerii zdjęć dla ofert.
 * - Przesyłania plików graficznych na serwer (upload).
 * - Usuwania zdjęć przez właścicieli.
 */
@RestController
@RequestMapping("/api/properties")
@RequiredArgsConstructor
public class GalleryController {

    private final GalleryService galleryService;

    /**
     * Pobiera listę wszystkich zdjęć przypisanych do konkretnej nieruchomości.
     * Endpoint ten jest zazwyczaj publiczny (widoczny dla każdego przeglądającego ofertę).
     *
     * @param propertyId ID nieruchomości, której galerię chcemy pobrać.
     * @return Obiekt zawierający listę URL-i do zdjęć oraz status operacji.
     */
    @GetMapping("/{propertyId}/gallery")
    public ResponseEntity<GalleryResponse> getGallery(@PathVariable Long propertyId) {
        GalleryResponse response = galleryService.getGallery(propertyId);
        return new ResponseEntity<>(response, response.getStatus());
    }

    /**
     * Umożliwia przesłanie pliku graficznego (zdjęcia) dla danej nieruchomości.
     *
     * Wymagania techniczne:
     * - Content-Type: multipart/form-data
     * - Parametr formularza: "file" (plik binarny)
     *
     * Bezpieczeństwo:
     * - Tylko uwierzytelniony właściciel nieruchomości może dodać zdjęcie.
     *
     * @param propertyId ID nieruchomości, do której dodajemy zdjęcie.
     * @param file Plik przesłany w żądaniu (MultipartFile).
     * @param connectedUser Zalogowany użytkownik (weryfikacja uprawnień właściciela).
     * @throws IOException W przypadku błędu odczytu strumienia pliku wejściowego.
     */
    @PostMapping(value = "/{propertyId}/gallery", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<APIResponseDto> uploadPhoto(
            @PathVariable Long propertyId,
            @RequestParam("file") MultipartFile file,
            Principal connectedUser
    ) throws IOException {
        APIResponseDto response = galleryService.uploadImage(propertyId, file, connectedUser.getName());
        return new ResponseEntity<>(response, response.getStatus());
    }

    /**
     * Usuwa wybrane zdjęcie z serwera i bazy danych.
     *
     * @param imageId Unikalne ID zdjęcia do usunięcia.
     * @param connectedUser Zalogowany użytkownik (musi być właścicielem nieruchomości powiązanej ze zdjęciem).
     * @return Status operacji.
     */
    @DeleteMapping("/gallery/{imageId}")
    public ResponseEntity<APIResponseDto> deletePhoto(
            @PathVariable Long imageId,
            Principal connectedUser
    ) {
        APIResponseDto response = galleryService.deleteImage(imageId, connectedUser.getName());
        return new ResponseEntity<>(response, response.getStatus());
    }
}