package com.M2forU.M2forU.calendar.dto;

import com.M2forU.M2forU.shared.dto.APIResponseDto;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class CalendarListResponse extends APIResponseDto {
    private List<CalendarEventDto> events;
}