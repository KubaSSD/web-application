package com.M2forU.M2forU.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


 // klasa DTO reprezentująca dane wejściowe potrzebne do stworzenia nowej opinii
 // wykorzystywana w kontrolerze z adnotacją @RequestBody

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateReviewRequest {
    private double rating;
    private String comment;
}