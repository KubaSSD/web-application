package com.M2forU.M2forU.alert.dto;

import com.M2forU.M2forU.alert.model.AlertStatus;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class AlertDto {
    private Long id;
    private String title;
    private String description;
    private AlertStatus status;
    private LocalDateTime createdAt;
}