package com.M2forU.M2forU.dossier.controller;

import com.M2forU.M2forU.dossier.dto.DossierResponse;
import com.M2forU.M2forU.dossier.service.DossierService;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Kontroler REST API zarządzający plikami dokumentacji (Dossier) przypisanymi do nieruchomości.
 *
 * Udostępnia endpointy do:
 * - Pobierania listy dokumentów (umowy, regulaminy, skany).
 * - Przesyłania nowych plików (obsługa multipart).
 * - Usuwania istniejących dokumentów.
 *
 * Służy do obsługi plików innych niż zdjęcia (np. PDF, DOCX), które są logicznie oddzielone od galerii wizualnej.
 */
@RestController
@RequestMapping("/api/properties")
@RequiredArgsConstructor
public class DossierController {

    private final DossierService dossierService;

    /**
     * Pobiera zestawienie wszystkich dokumentów dla wskazanej nieruchomości.
     *
     * @param propertyId ID nieruchomości.
     * @return Lista metadanych dokumentów (nazwa, data dodania, URL do pobrania).
     */
    @GetMapping("/{propertyId}/dossier")
    public ResponseEntity<DossierResponse> getDossier(@PathVariable Long propertyId) {
        DossierResponse response = dossierService.getDossier(propertyId);
        return new ResponseEntity<>(response, response.getStatus());
    }

    /**
     * Obsługuje upload pliku dokumentu (np. PDF, DOCX).
     *
     * Wymaga przesłania danych w formacie multipart/form-data z kluczem "file".
     *
     * @param propertyId ID nieruchomości, do której przypisany zostanie dokument.
     * @param file Przesyłany plik binarny.
     * @return Status operacji utworzenia zasobu.
     * @throws IOException W przypadku błędu odczytu strumienia danych.
     */
    @PostMapping(value = "/{propertyId}/dossier", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<APIResponseDto> uploadDocument(
            @PathVariable Long propertyId,
            @RequestParam("file") MultipartFile file
    ) throws IOException {
        APIResponseDto response = dossierService.uploadDocument(propertyId, file);
        return new ResponseEntity<>(response, response.getStatus());
    }

    /**
     * Usuwa wskazany dokument z serwera i bazy danych.
     *
     * @param documentId ID dokumentu do usunięcia.
     * @return Status operacji.
     */
    @DeleteMapping("/dossier/{documentId}")
    public ResponseEntity<APIResponseDto> deleteDocument(@PathVariable Long documentId) {
        APIResponseDto response = dossierService.deleteDocument(documentId);
        return new ResponseEntity<>(response, response.getStatus());
    }
}