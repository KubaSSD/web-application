package com.M2forU.M2forU.property.controller;

import com.M2forU.M2forU.property.dto.CreateGroupRequest;
import com.M2forU.M2forU.property.dto.PropertiesResponse;
import com.M2forU.M2forU.property.dto.PropertyGroupListResponse;
import com.M2forU.M2forU.property.service.PropertyGroupService;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class PropertyGroupController {

    private final PropertyGroupService groupService;

    @GetMapping
    public ResponseEntity<PropertyGroupListResponse> getAllGroups() {
        PropertyGroupListResponse response = groupService.getAllGroups();
        return new ResponseEntity<>(response, response.getStatus());
    }

    @PostMapping
    public ResponseEntity<APIResponseDto> createGroup(@RequestBody CreateGroupRequest request) {
        APIResponseDto response = groupService.createGroup(request);
        return new ResponseEntity<>(response, response.getStatus());
    }

    @DeleteMapping("/{groupId}")
    public ResponseEntity<APIResponseDto> deleteGroup(@PathVariable Long groupId) {
        APIResponseDto response = groupService.deleteGroup(groupId);
        return new ResponseEntity<>(response, response.getStatus());
    }

    @GetMapping("/{groupId}/properties")
    public ResponseEntity<PropertiesResponse> getPropertiesByGroup(@PathVariable Long groupId) {
        PropertiesResponse response = groupService.getPropertiesByGroup(groupId);
        return new ResponseEntity<>(response, response.getStatus());
    }

    @PutMapping("/properties/{propertyId}/assign/{groupId}")
    public ResponseEntity<APIResponseDto> assignProperty(@PathVariable Long propertyId, @PathVariable Long groupId, java.security.Principal principal) {
        APIResponseDto response = groupService.assignPropertyToGroup(propertyId, groupId, principal);
        return new ResponseEntity<>(response, response.getStatus());
    }

    @DeleteMapping("/properties/{propertyId}/remove")
    public ResponseEntity<APIResponseDto> removeProperty(@PathVariable Long propertyId, java.security.Principal principal) {
        APIResponseDto response = groupService.removePropertyFromGroup(propertyId, principal);
        return new ResponseEntity<>(response, response.getStatus());
    }
}