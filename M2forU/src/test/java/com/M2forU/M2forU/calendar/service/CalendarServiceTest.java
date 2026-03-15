package com.M2forU.M2forU.calendar.service;

import com.M2forU.M2forU.calendar.dto.CalendarListResponse;
import com.M2forU.M2forU.calendar.dto.CreateCalendarEventRequest;
import com.M2forU.M2forU.calendar.model.CalendarEvent;
import com.M2forU.M2forU.calendar.repository.CalendarEventRepository;
import com.M2forU.M2forU.property.model.Property;
import com.M2forU.M2forU.property.repository.PropertyRepository;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalendarServiceTest {

    @Mock
    private CalendarEventRepository calendarEventRepository;

    @Mock
    private PropertyRepository propertyRepository;

    @InjectMocks
    private CalendarService calendarService;

    @Test
    void createEvent_ShouldSaveEvent_WhenPropertyExists() {
        Long propertyId = 1L;
        LocalDateTime eventDate = LocalDateTime.now().plusDays(5);
        CreateCalendarEventRequest request = new CreateCalendarEventRequest("Przegląd", "Opis", eventDate);
        Property property = new Property();
        property.setId(propertyId);

        when(propertyRepository.findById(propertyId)).thenReturn(Optional.of(property));

        APIResponseDto response = calendarService.createEvent(propertyId, request);

        assertEquals(HttpStatus.CREATED, response.getStatus());

        ArgumentCaptor<CalendarEvent> eventCaptor = ArgumentCaptor.forClass(CalendarEvent.class);
        verify(calendarEventRepository).save(eventCaptor.capture());
        CalendarEvent savedEvent = eventCaptor.getValue();

        assertEquals("Przegląd", savedEvent.getTitle());
        assertEquals(eventDate, savedEvent.getEventDate());
        assertEquals(property, savedEvent.getProperty());
    }

    @Test
    void createEvent_ShouldThrowException_WhenPropertyNotFound() {
        Long propertyId = 99L;
        CreateCalendarEventRequest request = new CreateCalendarEventRequest("Tytuł", "Opis", LocalDateTime.now());

        when(propertyRepository.findById(propertyId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> calendarService.createEvent(propertyId, request));
        verify(calendarEventRepository, never()).save(any());
    }

    @Test
    void getEvents_ShouldReturnSortedList() {
        Long propertyId = 1L;
        CalendarEvent event = new CalendarEvent(10L, "Spotkanie", "Opis", LocalDateTime.now(), new Property());
        when(calendarEventRepository.findByPropertyIdOrderByEventDateAsc(propertyId)).thenReturn(List.of(event));

        CalendarListResponse response = calendarService.getEvents(propertyId);

        assertEquals(HttpStatus.OK, response.getStatus());
        assertEquals(1, response.getEvents().size());
        assertEquals("Spotkanie", response.getEvents().get(0).getTitle());
    }

    @Test
    void deleteEvent_ShouldDelete_WhenEventExists() {
        Long eventId = 10L;
        when(calendarEventRepository.existsById(eventId)).thenReturn(true);

        APIResponseDto response = calendarService.deleteEvent(eventId);

        assertEquals(HttpStatus.OK, response.getStatus());
        verify(calendarEventRepository).deleteById(eventId);
    }

    @Test
    void deleteEvent_ShouldThrowException_WhenEventNotFound() {
        Long eventId = 99L;
        when(calendarEventRepository.existsById(eventId)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> calendarService.deleteEvent(eventId));
        verify(calendarEventRepository, never()).deleteById(any());
    }
}