package com.M2forU.M2forU.alert.controller;

import com.M2forU.M2forU.alert.dto.AlertListResponse;
import com.M2forU.M2forU.alert.dto.CreateAlertRequest;
import com.M2forU.M2forU.alert.model.AlertStatus;
import com.M2forU.M2forU.alert.service.AlertService;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @GetMapping("/properties/{propertyId}/alerts")
    public ResponseEntity<AlertListResponse> getPropertyAlerts(@PathVariable Long propertyId) {
        AlertListResponse response = alertService.getAlerts(propertyId);
        return new ResponseEntity<>(response, response.getStatus());
    }

    @PostMapping("/properties/{propertyId}/alerts")
    public ResponseEntity<APIResponseDto> createAlert(
            @PathVariable Long propertyId,
            @RequestBody CreateAlertRequest request
    ) {
        APIResponseDto response = alertService.createAlert(propertyId, request);
        return new ResponseEntity<>(response, response.getStatus());
    }

    @PatchMapping("/alerts/{alertId}/status")
    public ResponseEntity<APIResponseDto> updateStatus(
            @PathVariable Long alertId,
            @RequestParam AlertStatus status
    ) {
        APIResponseDto response = alertService.updateAlertStatus(alertId, status);
        return new ResponseEntity<>(response, response.getStatus());
    }
}