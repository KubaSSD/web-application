package com.M2forU.M2forU.review.controller;

import com.M2forU.M2forU.review.dto.CreateReviewRequest;
import com.M2forU.M2forU.review.dto.ReviewListResponse;
import com.M2forU.M2forU.review.service.ReviewService;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController // obsługa rest i zwrot danych
@RequestMapping("/api") // prefiks dla adresów w kontrolerze
@RequiredArgsConstructor // Lombok
public class ReviewController {

    private final ReviewService reviewService;

   // pobieranie wszystkich opinii na podstawie id mieszkania
    @GetMapping("/properties/{propertyId}/reviews")
    public ResponseEntity<ReviewListResponse> getPropertyReviews(@PathVariable Long propertyId) {
        ReviewListResponse response = reviewService.getReviews(propertyId); // wywołanie serwisu aby pobrał listę opinii
        return new ResponseEntity<>(response, response.getStatus()); // zwrot odpowiedzi
    }

    // dodanie opinii do mieszkania podając jego id
    @PostMapping("/properties/{propertyId}/reviews")
    public ResponseEntity<APIResponseDto> addReview(
            @PathVariable Long propertyId, // pobranie id z url
            @RequestBody CreateReviewRequest request,  // pobranie danych z odpowiedzi
            Authentication authentication    // pobranie użytkownika dodającego komentarz
    ) {

        String userEmail = authentication.getName(); // adres email z pobranego uzytkownika

        APIResponseDto response = reviewService.addReview(propertyId, userEmail, request); // serwis dodajacy opinię

        return new ResponseEntity<>(response, response.getStatus());
    }

    // usuwanie opini o danym id
    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<APIResponseDto> deleteReview(
            @PathVariable Long reviewId,
            Authentication authentication
    ) {
        // sprawdzanie czy użytkownik usuwa własną opinie
        String userEmail = authentication.getName();

        // żądanie do usuwania
        APIResponseDto response = reviewService.deleteReview(reviewId, userEmail);
        // zwrot odpowiedzi
        return new ResponseEntity<>(response, response.getStatus());
    }
}