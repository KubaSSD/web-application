package com.M2forU.M2forU.calendar.controller;

import com.M2forU.M2forU.calendar.dto.CalendarListResponse;
import com.M2forU.M2forU.calendar.dto.CreateCalendarEventRequest;
import com.M2forU.M2forU.calendar.service.CalendarService;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CalendarController {

    private final CalendarService calendarService;

    @GetMapping("/properties/{propertyId}/calendar")
    public ResponseEntity<CalendarListResponse> getCalendarEvents(@PathVariable Long propertyId) {
        CalendarListResponse response = calendarService.getEvents(propertyId);
        return new ResponseEntity<>(response, response.getStatus());
    }

    @PostMapping("/properties/{propertyId}/calendar")
    public ResponseEntity<APIResponseDto> createCalendarEvent(
            @PathVariable Long propertyId,
            @RequestBody CreateCalendarEventRequest request
    ) {
        APIResponseDto response = calendarService.createEvent(propertyId, request);
        return new ResponseEntity<>(response, response.getStatus());
    }

    @DeleteMapping("/calendar/{eventId}")
    public ResponseEntity<APIResponseDto> deleteCalendarEvent(@PathVariable Long eventId) {
        APIResponseDto response = calendarService.deleteEvent(eventId);
        return new ResponseEntity<>(response, response.getStatus());
    }
}