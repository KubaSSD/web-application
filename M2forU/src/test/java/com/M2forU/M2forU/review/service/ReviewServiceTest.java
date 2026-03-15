package com.M2forU.M2forU.review.service;

import com.M2forU.M2forU.property.model.Property;
import com.M2forU.M2forU.property.repository.PropertyRepository;
import com.M2forU.M2forU.review.dto.CreateReviewRequest;
import com.M2forU.M2forU.review.dto.ReviewListResponse;
import com.M2forU.M2forU.review.model.Review;
import com.M2forU.M2forU.review.repository.ReviewRepository;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import com.M2forU.M2forU.user.model.User;
import com.M2forU.M2forU.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ReviewService reviewService;

    @Test
    void addReview_ShouldSaveReview_WhenNewReview() {
        Long propertyId = 1L;
        String userEmail = "test@example.com";
        CreateReviewRequest request = new CreateReviewRequest(4.5, "Great place");

        Property property = new Property();
        property.setId(propertyId);

        User user = new User();
        user.setId(10L);
        user.setEmail(userEmail);

        when(propertyRepository.findById(propertyId)).thenReturn(Optional.of(property));
        when(userRepository.findByEmail(userEmail)).thenReturn(Optional.of(user));
        when(reviewRepository.findByPropertyIdAndAuthorId(propertyId, user.getId())).thenReturn(Optional.empty());

        APIResponseDto response = reviewService.addReview(propertyId, userEmail, request);

        assertEquals(HttpStatus.CREATED, response.getStatus());

        ArgumentCaptor<Review> reviewCaptor = ArgumentCaptor.forClass(Review.class);
        verify(reviewRepository).save(reviewCaptor.capture());
        Review savedReview = reviewCaptor.getValue();

        assertEquals(4.5, savedReview.getRating());
        assertEquals("Great place", savedReview.getComment());
        assertEquals(property, savedReview.getProperty());
        assertEquals(user, savedReview.getAuthor());
    }

    @Test
    void addReview_ShouldUpdateReview_WhenAlreadyExists() {
        Long propertyId = 1L;
        String userEmail = "test@example.com";
        CreateReviewRequest request = new CreateReviewRequest(5.0, "Updated comment");

        User user = new User();
        user.setId(10L);
        user.setEmail(userEmail);

        Property property = new Property();
        property.setId(propertyId);

        Review existingReview = new Review();
        existingReview.setId(100L);
        existingReview.setAuthor(user);
        existingReview.setProperty(property);
        existingReview.setRating(3.0);
        existingReview.setComment("Old comment");

        when(propertyRepository.findById(propertyId)).thenReturn(Optional.of(property));
        when(userRepository.findByEmail(userEmail)).thenReturn(Optional.of(user));
        when(reviewRepository.findByPropertyIdAndAuthorId(propertyId, user.getId())).thenReturn(Optional.of(existingReview));

        APIResponseDto response = reviewService.addReview(propertyId, userEmail, request);

        assertEquals(HttpStatus.OK, response.getStatus());
        assertEquals("Updated comment", existingReview.getComment());
        assertEquals(5.0, existingReview.getRating());

        verify(reviewRepository).save(existingReview);
    }

    @Test
    void addReview_ShouldThrowException_WhenRatingInvalid() {
        Long propertyId = 1L;
        String userEmail = "test@example.com";
        CreateReviewRequest request = new CreateReviewRequest(6.0, "Too high");

        assertThrows(IllegalArgumentException.class, () -> reviewService.addReview(propertyId, userEmail, request));

        verify(reviewRepository, never()).save(any());
    }

    @Test
    void getReviews_ShouldReturnListAndCalculateAverage() {
        Long propertyId = 1L;
        User author = new User();
        author.setFirstName("Jan");
        author.setLastName("Kowalski");

        Review r1 = new Review(1L, 4.0, "Good", LocalDateTime.now(), new Property(), author);
        Review r2 = new Review(2L, 5.0, "Super", LocalDateTime.now(), new Property(), author);

        when(reviewRepository.findByPropertyIdOrderByCreatedAtDesc(propertyId)).thenReturn(List.of(r1, r2));

        ReviewListResponse response = reviewService.getReviews(propertyId);

        assertEquals(HttpStatus.OK, response.getStatus());
        assertEquals(2, response.getReviews().size());
        assertEquals(4.5, response.getAverageRating());
    }

    @Test
    void deleteReview_ShouldDelete_WhenUserIsAuthor() {
        Long reviewId = 1L;
        String userEmail = "owner@example.com";

        User author = new User();
        author.setEmail(userEmail);

        Review review = new Review();
        review.setId(reviewId);
        review.setAuthor(author);

        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(review));

        APIResponseDto response = reviewService.deleteReview(reviewId, userEmail);

        assertEquals(HttpStatus.OK, response.getStatus());
        verify(reviewRepository).delete(review);
    }

    @Test
    void deleteReview_ShouldThrowException_WhenUserIsNotAuthor() {
        Long reviewId = 1L;
        String userEmail = "hacker@example.com";

        User author = new User();
        author.setEmail("owner@example.com");

        Review review = new Review();
        review.setId(reviewId);
        review.setAuthor(author);

        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(review));

        assertThrows(SecurityException.class, () -> reviewService.deleteReview(reviewId, userEmail));
        verify(reviewRepository, never()).delete(any());
    }
}