package com.M2forU.M2forU.review.dto;

import com.M2forU.M2forU.shared.dto.APIResponseDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

import java.util.List;


// API response zawierająca listę opinii oraz dane zagregowane (średnia)
// dziedziczy po APIResponseDto, dzięki czemu zawiera też status HTTP i komunikat

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class ReviewListResponse extends APIResponseDto {
    private List<ReviewDto> reviews; // lista opinii
    private double averageRating; // srednia wartosc opinii
}