package com.M2forU.M2forU.review.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

// model danych przesyłany z serwera do klienta
// reprezentuje pojedynczą opinię gotową do wyświetlenia na stronie

@Data
@Builder
public class ReviewDto {
    private Long id;
    private double rating;
    private String comment;
    private String authorName;
    private LocalDateTime createdAt;
}

