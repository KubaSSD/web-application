package com.M2forU.M2forU.review.controller;

import com.M2forU.M2forU.config.JwtService;
import com.M2forU.M2forU.review.dto.CreateReviewRequest;
import com.M2forU.M2forU.review.dto.ReviewDto;
import com.M2forU.M2forU.review.dto.ReviewListResponse;
import com.M2forU.M2forU.review.service.ReviewService;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import com.M2forU.M2forU.user.service.CustomUserDetailsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReviewController.class)
@AutoConfigureMockMvc(addFilters = false)
class ReviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReviewService reviewService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getPropertyReviews_ShouldReturnOkAndList() throws Exception {
        Long propertyId = 1L;
        ReviewDto reviewDto = ReviewDto.builder()
                .id(10L)
                .rating(5.0)
                .comment("Nice")
                .createdAt(LocalDateTime.now())
                .build();

        ReviewListResponse response = ReviewListResponse.builder()
                .status(HttpStatus.OK)
                .reviews(List.of(reviewDto))
                .averageRating(5.0)
                .build();

        when(reviewService.getReviews(propertyId)).thenReturn(response);

        mockMvc.perform(get("/api/properties/{propertyId}/reviews", propertyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OK"))
                .andExpect(jsonPath("$.averageRating").value(5.0))
                .andExpect(jsonPath("$.reviews[0].comment").value("Nice"));
    }

    @Test
    void addReview_ShouldReturnCreated() throws Exception {
        Long propertyId = 1L;
        CreateReviewRequest request = new CreateReviewRequest(4.5, "Great");
        String userEmail = "user@example.com";

        APIResponseDto apiResponse = APIResponseDto.builder()
                .status(HttpStatus.CREATED)
                .message("Review added successfully")
                .build();

        when(reviewService.addReview(eq(propertyId), eq(userEmail), any(CreateReviewRequest.class)))
                .thenReturn(apiResponse);

        TestingAuthenticationToken principal = new TestingAuthenticationToken(userEmail, null);

        mockMvc.perform(post("/api/properties/{propertyId}/reviews", propertyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .principal(principal))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Review added successfully"));
    }

    @Test
    void deleteReview_ShouldReturnOk() throws Exception {
        Long reviewId = 10L;
        String userEmail = "user@example.com";

        APIResponseDto apiResponse = APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Review deleted successfully")
                .build();

        when(reviewService.deleteReview(reviewId, userEmail)).thenReturn(apiResponse);

        TestingAuthenticationToken principal = new TestingAuthenticationToken(userEmail, null);

        mockMvc.perform(delete("/api/reviews/{reviewId}", reviewId)
                        .principal(principal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Review deleted successfully"));
    }
}