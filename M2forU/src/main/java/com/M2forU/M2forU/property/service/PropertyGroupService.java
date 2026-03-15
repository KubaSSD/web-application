package com.M2forU.M2forU.property.service;

import com.M2forU.M2forU.property.dto.*;
import com.M2forU.M2forU.property.model.Property;
import com.M2forU.M2forU.property.model.PropertyGroup;
import com.M2forU.M2forU.property.repository.PropertyGroupRepository;
import com.M2forU.M2forU.property.repository.PropertyRepository;
import com.M2forU.M2forU.user.model.User;
import com.M2forU.M2forU.user.repository.UserRepository;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PropertyGroupService {

    private final PropertyGroupRepository groupRepository;
    private final PropertyRepository propertyRepository;
    private final PropertyService propertyService;
    private final UserRepository userRepository;

    public PropertyGroupListResponse getAllGroups() {
        List<PropertyGroupDto> dtos = groupRepository.findAll().stream()
                .map(g -> PropertyGroupDto.builder()
                        .id(g.getId())
                        .name(g.getName())
                        .description(g.getDescription())
                        .build())
                .collect(Collectors.toList());

        return PropertyGroupListResponse.builder()
                .status(HttpStatus.OK)
                .message("Pobrano listę grup")
                .groups(dtos)
                .build();
    }

    @Transactional
    public APIResponseDto createGroup(CreateGroupRequest request) {
        PropertyGroup group = new PropertyGroup();
        group.setName(request.getName());
        group.setDescription(request.getDescription());
        groupRepository.save(group);

        return APIResponseDto.builder()
                .status(HttpStatus.CREATED)
                .message("Utworzono grupę pomyślnie")
                .build();
    }

    // Usuwanie grupy nie usuwa nieruchomości, a jedynie "odpina" je od grupy
    @Transactional
    public APIResponseDto deleteGroup(Long groupId) {
        PropertyGroup group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono grupy"));

        List<Property> properties = propertyRepository.findByPropertyGroup_Id(groupId);
        for (Property property : properties) {
            property.setPropertyGroup(null);
            propertyRepository.save(property);
        }

        groupRepository.delete(group);

        return APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Grupa została usunięta pomyślnie")
                .build();
    }

    @Transactional
    public APIResponseDto assignPropertyToGroup(Long propertyId, Long groupId, Principal connectedUser) {
        User currentUser = userRepository.findByEmail(connectedUser.getName())
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono mieszkania"));
        PropertyGroup group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono grupy"));

        if (!property.getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Nie możesz edytować nie swojego mieszkania");
        }

        property.setPropertyGroup(group);
        propertyRepository.save(property);

        return APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Mieszkanie przypisane do grupy")
                .build();
    }

    @Transactional
    public APIResponseDto removePropertyFromGroup(Long propertyId, Principal connectedUser) {
        User currentUser = userRepository.findByEmail(connectedUser.getName())
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono mieszkania"));

        if (!property.getOwner().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Nie możesz edytować nie swojego mieszkania");
        }

        property.setPropertyGroup(null);
        propertyRepository.save(property);

        return APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Mieszkanie usunięte z grupy")
                .build();
    }

    public PropertiesResponse getPropertiesByGroup(Long groupId) {
        if (!groupRepository.existsById(groupId)) {
            throw new RuntimeException("Nie znaleziono grupy");
        }

        List<PropertyDto> propertyDtos = propertyRepository.findByPropertyGroup_Id(groupId)
                .stream()
                .map(propertyService::mapToDto)
                .collect(Collectors.toList());

        return PropertiesResponse.builder()
                .status(HttpStatus.OK)
                .message("Pobrano mieszkania dla grupy")
                .properties(propertyDtos)
                .build();
    }
}