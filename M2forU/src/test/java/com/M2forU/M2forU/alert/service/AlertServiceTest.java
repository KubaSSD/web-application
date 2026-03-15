package com.M2forU.M2forU.alert.service;

import com.M2forU.M2forU.alert.dto.AlertListResponse;
import com.M2forU.M2forU.alert.dto.CreateAlertRequest;
import com.M2forU.M2forU.alert.model.Alert;
import com.M2forU.M2forU.alert.model.AlertStatus;
import com.M2forU.M2forU.alert.repository.AlertRepository;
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
class AlertServiceTest {

    @Mock
    private AlertRepository alertRepository;

    @Mock
    private PropertyRepository propertyRepository;

    @InjectMocks
    private AlertService alertService;

    @Test
    void createAlert_ShouldSaveAlert_WhenPropertyExists() {
        Long propertyId = 1L;
        CreateAlertRequest request = new CreateAlertRequest("Kran", "Cieknie woda");
        Property property = new Property();
        property.setId(propertyId);

        when(propertyRepository.findById(propertyId)).thenReturn(Optional.of(property));

        APIResponseDto response = alertService.createAlert(propertyId, request);

        assertEquals(HttpStatus.CREATED, response.getStatus());

        ArgumentCaptor<Alert> alertCaptor = ArgumentCaptor.forClass(Alert.class);
        verify(alertRepository).save(alertCaptor.capture());
        Alert savedAlert = alertCaptor.getValue();

        assertEquals("Kran", savedAlert.getTitle());
        assertEquals("Cieknie woda", savedAlert.getDescription());
        assertEquals(property, savedAlert.getProperty());
    }

    @Test
    void createAlert_ShouldThrowException_WhenPropertyNotFound() {
        Long propertyId = 99L;
        CreateAlertRequest request = new CreateAlertRequest("Tytuł", "Opis");

        when(propertyRepository.findById(propertyId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> alertService.createAlert(propertyId, request));
        verify(alertRepository, never()).save(any());
    }

    @Test
    void getAlerts_ShouldReturnListOfAlerts() {
        Long propertyId = 1L;
        Alert alert = new Alert(10L, "Awaria", "Opis", AlertStatus.NEW, LocalDateTime.now(), new Property());
        when(alertRepository.findByPropertyIdOrderByCreatedAtDesc(propertyId)).thenReturn(List.of(alert));

        AlertListResponse response = alertService.getAlerts(propertyId);

        assertEquals(HttpStatus.OK, response.getStatus());
        assertEquals(1, response.getAlerts().size());
        assertEquals("Awaria", response.getAlerts().get(0).getTitle());
        assertEquals(AlertStatus.NEW, response.getAlerts().get(0).getStatus());
    }

    @Test
    void updateAlertStatus_ShouldUpdateStatus_WhenAlertExists() {
        Long alertId = 10L;
        Alert alert = new Alert();
        alert.setId(alertId);
        alert.setStatus(AlertStatus.NEW);

        when(alertRepository.findById(alertId)).thenReturn(Optional.of(alert));

        APIResponseDto response = alertService.updateAlertStatus(alertId, AlertStatus.IN_PROGRESS);

        assertEquals(HttpStatus.OK, response.getStatus());
        assertEquals(AlertStatus.IN_PROGRESS, alert.getStatus());
        verify(alertRepository).save(alert);
    }
}