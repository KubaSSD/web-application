package com.M2forU.M2forU.calendar.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class CalendarEventDto {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime eventDate;
}