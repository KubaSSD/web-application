package com.M2forU.M2forU.review.service;

import com.M2forU.M2forU.property.model.Property;
import com.M2forU.M2forU.property.repository.PropertyRepository;
import com.M2forU.M2forU.review.dto.CreateReviewRequest;
import com.M2forU.M2forU.review.dto.ReviewDto;
import com.M2forU.M2forU.review.dto.ReviewListResponse;
import com.M2forU.M2forU.review.model.Review;
import com.M2forU.M2forU.review.repository.ReviewRepository;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import com.M2forU.M2forU.user.model.User;
import com.M2forU.M2forU.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;

    public ReviewListResponse getReviews(Long propertyId) {
        // pobieramy listę wszystkich opinii dla mieszkania
        List<Review> reviews = reviewRepository.findByPropertyIdOrderByCreatedAtDesc(propertyId);

        // liczymy średnią ocen za pomocą streamów
        double average = reviews.stream()
                .mapToDouble(Review::getRating)
                .average()
                .orElse(0.0);

        // jedno miejsce po przecinku
        average = Math.round(average * 10.0) / 10.0;

        // lista z bazy na liste gotową do frontendu
        List<ReviewDto> reviewDtos = reviews.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return ReviewListResponse.builder()
                .status(HttpStatus.OK)
                .message("Pobrano opinie")
                .reviews(reviewDtos)
                .averageRating(average)
                .build();
    }

    @Transactional
    public APIResponseDto addReview(Long propertyId, String userEmail, CreateReviewRequest request) {
        // sprawdzanie poprawnosci gwiazdek
        if (request.getRating() < 1 || request.getRating() > 5) {
            throw new IllegalArgumentException("Ocena musi być w przedziale 1-5");
        }

        // szukamy nieruchomości i usera w bazie , inaczej błąd
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono nieruchomości"));

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));

        // sprawdzamy czy ten konkretny user już wcześniej oceniał to miejsce
        Optional<Review> existingReview = reviewRepository.findByPropertyIdAndAuthorId(propertyId, user.getId());

        if (existingReview.isPresent()) {
            // jeśli już oceniał to nie robimy nowego wpisu tylko edytujemy stary
            Review review = existingReview.get();
            review.setRating(request.getRating());
            review.setComment(request.getComment());
            review.setCreatedAt(LocalDateTime.now());

            reviewRepository.save(review);

            return APIResponseDto.builder()
                    .status(HttpStatus.OK)
                    .message("Twoja opinia została zaktualizowana")
                    .build();
        } else {
            // jeśli to pierwsza ocena tego usera to tworzymy nową encję
            Review review = new Review();
            review.setRating(request.getRating());
            review.setComment(request.getComment());
            review.setProperty(property);
            review.setAuthor(user);

            reviewRepository.save(review);

            return APIResponseDto.builder()
                    .status(HttpStatus.CREATED)
                    .message("Dodano opinię")
                    .build();
        }
    }

    @Transactional
    public APIResponseDto deleteReview(Long reviewId, String userEmail) {
        // sprawdzamy czy opinia w ogóle istnieje
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono opinii"));

        // blokada żeby nikt nie usunął cudzej opinii
        if (!review.getAuthor().getEmail().equals(userEmail)) {
            throw new SecurityException("Możesz usuwać tylko swoje opinie");
        }

        reviewRepository.delete(review);

        return APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Opinia usunięta")
                .build();
    }

    // metoda pomocnicza do przepisywania danych z bazy do opakowania danych wysyłanego do klienta
    private ReviewDto mapToDto(Review review) {
        return ReviewDto.builder()
                .id(review.getId())
                .rating(review.getRating())
                .comment(review.getComment())
                .authorName(review.getAuthor().getFirstName())
                .createdAt(review.getCreatedAt())
                .build();
    }
}