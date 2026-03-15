package com.M2forU.M2forU.property.dto;

import lombok.*;
import org.springframework.http.HttpStatus;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PropertyHistoryResponse {
    private HttpStatus status;
    private String message;
    private List<PropertyEventDto> events;
}