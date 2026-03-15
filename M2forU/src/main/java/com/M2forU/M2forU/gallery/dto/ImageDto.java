package com.M2forU.M2forU.gallery.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ImageDto {
    private Long id;
    private String url;
    private boolean isMain;
}