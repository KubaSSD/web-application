package com.M2forU.M2forU.calendar.controller;

import com.M2forU.M2forU.calendar.dto.CalendarEventDto;
import com.M2forU.M2forU.calendar.dto.CalendarListResponse;
import com.M2forU.M2forU.calendar.dto.CreateCalendarEventRequest;
import com.M2forU.M2forU.calendar.service.CalendarService;
import com.M2forU.M2forU.config.JwtService;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import com.M2forU.M2forU.user.service.CustomUserDetailsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CalendarController.class)
@AutoConfigureMockMvc(addFilters = false)
class CalendarControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CalendarService calendarService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getCalendarEvents_ShouldReturnOkAndList() throws Exception {
        Long propertyId = 1L;
        CalendarEventDto eventDto = CalendarEventDto.builder()
                .id(10L)
                .title("Wizyta")
                .eventDate(LocalDateTime.now())
                .build();

        CalendarListResponse response = CalendarListResponse.builder()
                .status(HttpStatus.OK)
                .events(List.of(eventDto))
                .build();

        when(calendarService.getEvents(propertyId)).thenReturn(response);

        mockMvc.perform(get("/api/properties/{propertyId}/calendar", propertyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OK"))
                .andExpect(jsonPath("$.events[0].title").value("Wizyta"));
    }

    @Test
    void createCalendarEvent_ShouldReturnCreated() throws Exception {
        Long propertyId = 1L;
        CreateCalendarEventRequest request = new CreateCalendarEventRequest("Tytuł", "Opis", LocalDateTime.now());
        APIResponseDto apiResponse = APIResponseDto.builder()
                .status(HttpStatus.CREATED)
                .message("Calendar event created successfully")
                .build();

        when(calendarService.createEvent(eq(propertyId), any(CreateCalendarEventRequest.class)))
                .thenReturn(apiResponse);

        mockMvc.perform(post("/api/properties/{propertyId}/calendar", propertyId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Calendar event created successfully"));
    }

    @Test
    void deleteCalendarEvent_ShouldReturnOk() throws Exception {
        Long eventId = 10L;
        APIResponseDto apiResponse = APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Deleted")
                .build();

        when(calendarService.deleteEvent(eventId)).thenReturn(apiResponse);

        mockMvc.perform(delete("/api/calendar/{eventId}", eventId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Deleted"));
    }
}