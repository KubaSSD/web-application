package com.M2forU.M2forU.calendar.service;

import com.M2forU.M2forU.calendar.dto.CalendarEventDto;
import com.M2forU.M2forU.calendar.dto.CalendarListResponse;
import com.M2forU.M2forU.calendar.dto.CreateCalendarEventRequest;
import com.M2forU.M2forU.calendar.model.CalendarEvent;
import com.M2forU.M2forU.calendar.repository.CalendarEventRepository;
import com.M2forU.M2forU.property.model.Property;
import com.M2forU.M2forU.property.repository.PropertyRepository;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CalendarService {

    private final CalendarEventRepository calendarEventRepository;
    private final PropertyRepository propertyRepository;

    @Transactional
    public APIResponseDto createEvent(Long propertyId, CreateCalendarEventRequest request) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        CalendarEvent event = new CalendarEvent();
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setEventDate(request.getEventDate());
        event.setProperty(property);

        calendarEventRepository.save(event);

        return APIResponseDto.builder()
                .status(HttpStatus.CREATED)
                .message("Calendar event created successfully")
                .build();
    }

    public CalendarListResponse getEvents(Long propertyId) {
        List<CalendarEventDto> events = calendarEventRepository.findByPropertyIdOrderByEventDateAsc(propertyId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return CalendarListResponse.builder()
                .status(HttpStatus.OK)
                .events(events)
                .build();
    }

    @Transactional
    public APIResponseDto deleteEvent(Long eventId) {
        if (!calendarEventRepository.existsById(eventId)) {
            throw new RuntimeException("Event not found");
        }
        calendarEventRepository.deleteById(eventId);

        return APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Calendar event deleted successfully")
                .build();
    }

    private CalendarEventDto mapToDto(CalendarEvent event) {
        return CalendarEventDto.builder()
                .id(event.getId())
                .title(event.getTitle())
                .description(event.getDescription())
                .eventDate(event.getEventDate())
                .build();
    }
}