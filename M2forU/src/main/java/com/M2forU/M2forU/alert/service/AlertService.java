package com.M2forU.M2forU.alert.service;

import com.M2forU.M2forU.alert.dto.AlertDto;
import com.M2forU.M2forU.alert.dto.AlertListResponse;
import com.M2forU.M2forU.alert.dto.CreateAlertRequest;
import com.M2forU.M2forU.alert.model.Alert;
import com.M2forU.M2forU.alert.model.AlertStatus;
import com.M2forU.M2forU.alert.repository.AlertRepository;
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
public class AlertService {

    private final AlertRepository alertRepository;
    private final PropertyRepository propertyRepository;

    @Transactional
    public APIResponseDto createAlert(Long propertyId, CreateAlertRequest request) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        Alert alert = new Alert();
        alert.setTitle(request.getTitle());
        alert.setDescription(request.getDescription());
        alert.setProperty(property);

        alertRepository.save(alert);

        return APIResponseDto.builder()
                .status(HttpStatus.CREATED)
                .message("Alert reported successfully")
                .build();
    }

    public AlertListResponse getAlerts(Long propertyId) {
        List<AlertDto> alerts = alertRepository.findByPropertyIdOrderByCreatedAtDesc(propertyId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return AlertListResponse.builder()
                .status(HttpStatus.OK)
                .alerts(alerts)
                .build();
    }

    @Transactional
    public APIResponseDto updateAlertStatus(Long alertId, AlertStatus newStatus) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Alert not found"));

        alert.setStatus(newStatus);
        alertRepository.save(alert);

        return APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Alert status updated")
                .build();
    }

    private AlertDto mapToDto(Alert alert) {
        return AlertDto.builder()
                .id(alert.getId())
                .title(alert.getTitle())
                .description(alert.getDescription())
                .status(alert.getStatus())
                .createdAt(alert.getCreatedAt())
                .build();
    }
}