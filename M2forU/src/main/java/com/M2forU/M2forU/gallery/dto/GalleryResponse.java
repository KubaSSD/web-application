package com.M2forU.M2forU.gallery.dto;

import com.M2forU.M2forU.shared.dto.APIResponseDto;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import org.springframework.http.HttpStatus;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class GalleryResponse extends APIResponseDto {
    private List<ImageDto> images;
}