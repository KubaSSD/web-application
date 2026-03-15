package com.M2forU.M2forU.dossier.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class DocumentDto {
    private Long id;
    private String name;
    private String url;
    private LocalDateTime uploadDate;
}