package com.M2forU.M2forU.property.dto;

import com.M2forU.M2forU.property.model.PropertyEventType;
import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PropertyEventDto {
    private Long id;
    private String userEmail;
    private String userFullName;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private PropertyEventType type;
    private String description;
}