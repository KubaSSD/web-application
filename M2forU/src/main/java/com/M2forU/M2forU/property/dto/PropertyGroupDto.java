package com.M2forU.M2forU.property.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PropertyGroupDto {
    private Long id;
    private String name;
    private String description;
}