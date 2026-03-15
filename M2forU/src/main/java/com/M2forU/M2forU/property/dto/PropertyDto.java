package com.M2forU.M2forU.property.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PropertyDto {
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private Double area;
    private Integer roomCount;
    private AddressDto address;
    private String ownerEmail;
    private String tenantEmail;
    private boolean isPromoted;
    private boolean isActive;
    private Double averageRating;
    private Long propertyGroupId;
    private String mainImageUrl;
}