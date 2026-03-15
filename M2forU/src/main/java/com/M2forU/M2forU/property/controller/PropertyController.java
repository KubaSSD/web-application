package com.M2forU.M2forU.property.controller;

import com.M2forU.M2forU.shared.dto.APIResponseDto;
import com.M2forU.M2forU.property.dto.PropertyRequest;
import com.M2forU.M2forU.property.dto.PropertyResponse;
import com.M2forU.M2forU.property.dto.PropertyHistoryResponse;
import com.M2forU.M2forU.property.dto.PropertiesResponse;
import com.M2forU.M2forU.property.service.PropertyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.security.Principal;

@RestController
@RequestMapping("/api/properties")
@RequiredArgsConstructor
public class PropertyController {

    private final PropertyService propertyService;

    // Publiczny endpoint do wyszukiwania z opcjonalnymi filtrami
    @GetMapping("/search")
    public ResponseEntity<PropertiesResponse> searchProperties(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Integer rooms) {
        PropertiesResponse response = propertyService.searchProperties(city, minPrice, maxPrice, rooms);
        return new ResponseEntity<>(response, response.getStatus());
    }

    // Zwraca nieruchomości należące do zalogowanego użytkownika (Właściciel)
    @GetMapping("/owned")
    public ResponseEntity<PropertiesResponse> getOwnedProperties(Principal connectedUser) {
        PropertiesResponse response = propertyService.getOwnedProperties(connectedUser);
        return new ResponseEntity<>(response, response.getStatus());
    }

    // Zwraca nieruchomości, które zalogowany użytkownik wynajmuje (Najemca)
    @GetMapping("/rented")
    public ResponseEntity<PropertiesResponse> getRentedProperties(Principal connectedUser) {
        PropertiesResponse response = propertyService.getRentedProperties(connectedUser);
        return new ResponseEntity<>(response, response.getStatus());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PropertyResponse> getPropertyById(@PathVariable Long id) {
        PropertyResponse response = propertyService.getPropertyById(id);
        return new ResponseEntity<>(response, response.getStatus());
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<PropertyHistoryResponse> getPropertyHistory(@PathVariable Long id) {
        PropertyHistoryResponse response = propertyService.getPropertyHistory(id);
        return new ResponseEntity<>(response, response.getStatus());
    }

    @PostMapping
    public ResponseEntity<APIResponseDto> addProperty(
            @RequestBody @Valid PropertyRequest request,
            Principal connectedUser
    ) {
        APIResponseDto response = propertyService.addProperty(request, connectedUser);
        return new ResponseEntity<>(response, response.getStatus());
    }

    @PutMapping("/{id}")
    public ResponseEntity<APIResponseDto> updateProperty(
            @PathVariable Long id,
            @RequestBody @Valid PropertyRequest request,
            Principal connectedUser
    ) {
        APIResponseDto response = propertyService.updateProperty(id, request, connectedUser);
        return new ResponseEntity<>(response, response.getStatus());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponseDto> deleteProperty(
            @PathVariable Long id,
            Principal connectedUser
    ) {
        APIResponseDto response = propertyService.deleteProperty(id, connectedUser);
        return new ResponseEntity<>(response, response.getStatus());
    }

    // Przełącznik: włącz/wyłącz promowanie oferty
    @PatchMapping("/{id}/promote")
    public ResponseEntity<APIResponseDto> togglePromotion(@PathVariable Long id, Principal connectedUser) {
        APIResponseDto response = propertyService.togglePromotion(id, connectedUser);
        return new ResponseEntity<>(response, response.getStatus());
    }

    // Przełącznik: pokaż/ukryj ofertę (status aktywny)
    @PatchMapping("/{id}/active")
    public ResponseEntity<APIResponseDto> toggleActive(@PathVariable Long id, Principal connectedUser) {
        APIResponseDto response = propertyService.toggleActive(id, connectedUser);
        return new ResponseEntity<>(response, response.getStatus());
    }

    // Przełącznik: dodaj/usuń z ulubionych
    @PostMapping("/{id}/favorite")
    public ResponseEntity<APIResponseDto> toggleFavorite(@PathVariable Long id, Principal connectedUser) {
        APIResponseDto response = propertyService.toggleFavorite(id, connectedUser);
        return new ResponseEntity<>(response, response.getStatus());
    }

    @GetMapping("/favorites")
    public ResponseEntity<PropertiesResponse> getFavoriteProperties(Principal connectedUser) {
        PropertiesResponse response = propertyService.getFavoriteProperties(connectedUser);
        return new ResponseEntity<>(response, response.getStatus());
    }
}