package com.M2forU.M2forU.property.service;

import com.M2forU.M2forU.gallery.model.Image;
import com.M2forU.M2forU.model.Address;
import com.M2forU.M2forU.property.model.Property;
import com.M2forU.M2forU.user.model.User;
import com.M2forU.M2forU.property.dto.*;
import com.M2forU.M2forU.property.repository.PropertyRepository;
import com.M2forU.M2forU.user.repository.UserRepository;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import com.M2forU.M2forU.property.model.PropertyEvent;
import com.M2forU.M2forU.property.model.PropertyEventType;
import com.M2forU.M2forU.property.repository.PropertyEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final PropertyEventRepository propertyEventRepository;

    // Pobiera nieruchomości, których użytkownik jest właścicielem
    @Transactional(readOnly = true)
    public PropertiesResponse getOwnedProperties(Principal connectedUser) {
        User user = getUser(connectedUser);

        List<Property> properties = propertyRepository.findByOwner_Id(user.getId());

        List<PropertyDto> propertyDtos = properties.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return PropertiesResponse.builder()
                .status(HttpStatus.OK)
                .message("Pobrano listę Twoich nieruchomości")
                .properties(propertyDtos)
                .build();
    }

    // Pobiera nieruchomości, w których użytkownik jest aktualnie przypisany jako najemca
    @Transactional(readOnly = true)
    public PropertiesResponse getRentedProperties(Principal connectedUser) {
        User user = getUser(connectedUser);

        List<PropertyDto> propertyDtos = propertyRepository.findByTenant_Id(user.getId())
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return PropertiesResponse.builder()
                .status(HttpStatus.OK)
                .message("Pobrano listę wynajmowanych nieruchomości")
                .properties(propertyDtos)
                .build();
    }

    // Wyszukiwanie publiczne z filtrami (cena, miasto, liczba pokoi)
    @Transactional(readOnly = true)
    public PropertiesResponse searchProperties(String city, BigDecimal minPrice, BigDecimal maxPrice, Integer rooms) {
        List<Property> properties = propertyRepository.searchProperties(city, minPrice, maxPrice, rooms);

        List<PropertyDto> propertyDtos = properties.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return PropertiesResponse.builder()
                .status(HttpStatus.OK)
                .message("Wyniki wyszukiwania")
                .properties(propertyDtos)
                .build();
    }

    @Transactional(readOnly = true)
    public PropertyResponse getPropertyById(Long id) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono mieszkania o id: " + id));

        return PropertyResponse.builder()
                .status(HttpStatus.OK)
                .message("Pobrano szczegóły nieruchomości")
                .property(mapToDto(property))
                .build();
    }

    // Pobiera historię zdarzeń (np. remonty, okresy najmu) dla danej nieruchomości
    public PropertyHistoryResponse getPropertyHistory(Long propertyId) {
        if (!propertyRepository.existsById(propertyId)) {
            throw new RuntimeException("Nie znaleziono mieszkania");
        }

        List<PropertyEventDto> events = propertyEventRepository.findByPropertyIdOrderByStartDateDesc(propertyId)
                .stream()
                .map(this::mapToEventDto)
                .collect(Collectors.toList());

        return PropertyHistoryResponse.builder()
                .status(HttpStatus.OK)
                .message("Pobrano historię nieruchomości")
                .events(events)
                .build();
    }

    @Transactional
    public APIResponseDto addProperty(PropertyRequest request, Principal connectedUser) {
        User owner = getUser(connectedUser);

        Property property = new Property();
        property.setOwner(owner);

        // Mapowanie pól z requestu na encję (w tym obsługa adresu i najemcy)
        mapRequestToEntity(request, property);

        propertyRepository.save(property);

        return APIResponseDto.builder()
                .message("Mieszkanie zostało dodane pomyślnie")
                .status(HttpStatus.CREATED)
                .build();
    }

    @Transactional
    public APIResponseDto updateProperty(Long propertyId, PropertyRequest request, Principal connectedUser) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono mieszkania"));

        // Sprawdzenie, czy edytujący jest faktycznym właścicielem
        validateOwnership(property, connectedUser);

        mapRequestToEntity(request, property);

        propertyRepository.save(property);

        return APIResponseDto.builder()
                .message("Mieszkanie zostało zaktualizowane pomyślnie")
                .status(HttpStatus.OK)
                .build();
    }

    @Transactional
    public APIResponseDto deleteProperty(Long propertyId, Principal connectedUser) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono mieszkania"));

        validateOwnership(property, connectedUser);

        propertyRepository.delete(property);

        return APIResponseDto.builder()
                .message("Mieszkanie zostało usunięte pomyślnie")
                .status(HttpStatus.OK)
                .build();
    }

    // Przełącznik promowania oferty (wpływa na sortowanie w wyszukiwaniu)
    @Transactional
    public APIResponseDto togglePromotion(Long propertyId, Principal connectedUser) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono mieszkania"));

        validateOwnership(property, connectedUser);

        property.setPromoted(!property.isPromoted());
        propertyRepository.save(property);

        String status = property.isPromoted() ? "promowane" : "niepromowane";
        return APIResponseDto.builder()
                .message("Mieszkanie jest teraz " + status)
                .status(HttpStatus.OK)
                .build();
    }

    // Przełącznik widoczności oferty (ukrywa ofertę w wynikach wyszukiwania)
    @Transactional
    public APIResponseDto toggleActive(Long propertyId, Principal connectedUser) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono mieszkania"));
        validateOwnership(property, connectedUser);
        property.setActive(!property.isActive());
        propertyRepository.save(property);
        return APIResponseDto.builder()
                .message(property.isActive() ? "Ogłoszenie jest teraz widoczne" : "Ogłoszenie zostało ukryte")
                .status(HttpStatus.OK)
                .build();
    }

    // Dodawanie/usuwanie z ulubionych dla aktualnie zalogowanego użytkownika
    @Transactional
    public APIResponseDto toggleFavorite(Long propertyId, Principal connectedUser) {
        User user = getUser(connectedUser);
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono mieszkania o id: " + propertyId));

        if (user.getFavoriteProperties().contains(property)) {
            user.getFavoriteProperties().remove(property);
            userRepository.save(user);
            return APIResponseDto.builder()
                    .message("Mieszkanie usunięte z ulubionych")
                    .status(HttpStatus.OK)
                    .build();
        } else {
            user.getFavoriteProperties().add(property);
            userRepository.save(user);
            return APIResponseDto.builder()
                    .message("Mieszkanie dodane do ulubionych")
                    .status(HttpStatus.OK)
                    .build();
        }
    }

    @Transactional(readOnly = true)
    public PropertiesResponse getFavoriteProperties(Principal connectedUser) {
        User user = getUser(connectedUser);

        List<PropertyDto> favoriteDtos = user.getFavoriteProperties().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return PropertiesResponse.builder()
                .status(HttpStatus.OK)
                .message("Pobrano listę Twoich ulubionych mieszkań")
                .properties(favoriteDtos)
                .build();
    }

    // Helper: weryfikacja czy requester jest właścicielem zasobu
    private void validateOwnership(Property property, Principal connectedUser) {
        if (!property.getOwner().getEmail().equals(connectedUser.getName())) {
            throw new RuntimeException("Brak uprawnień do edycji tego mieszkania");
        }
    }

    private User getUser(Principal connectedUser) {
        return userRepository.findByEmail(connectedUser.getName())
                .orElseThrow(() -> new RuntimeException("Nie znaleziono użytkownika"));
    }

    /**
     * Automatycznie zarządza historią zdarzeń (PropertyEvent) przy zmianie najemcy.
     * 1. Jeśli najemca się nie zmienił - nie rób nic.
     * 2. Jeśli stary najemca odchodzi - zamknij jego otwarty event (ustaw endDate).
     * 3. Jeśli nowy najemca przychodzi - utwórz nowy event typu LEASE.
     */
    private void handleTenantHistory(Property property, User newTenant) {
        User currentTenant = property.getTenant();

        if (currentTenant == null && newTenant == null)
            return;
        if (currentTenant != null && newTenant != null && currentTenant.getId().equals(newTenant.getId()))
            return;

        // Zamknij obecną umowę, jeśli istnieje
        propertyEventRepository.findFirstByPropertyIdAndTypeAndEndDateIsNullOrderByStartDateDesc(
                property.getId(), PropertyEventType.LEASE).ifPresent(event -> {
            event.setEndDate(LocalDateTime.now());
            propertyEventRepository.save(event);
        });

        // Otwórz nową umowę dla nowego najemcy
        if (newTenant != null) {
            PropertyEvent newEvent = PropertyEvent.builder()
                    .property(property)
                    .user(newTenant)
                    .type(PropertyEventType.LEASE)
                    .startDate(LocalDateTime.now())
                    .description("Rozpoczęcie najmu przez lokatora: " + newTenant.getEmail())
                    .build();
            propertyEventRepository.save(newEvent);
        }
    }

    private void mapRequestToEntity(PropertyRequest request, Property property) {
        property.setTitle(request.getTitle());
        property.setDescription(request.getDescription());
        property.setPrice(request.getPrice());
        property.setArea(request.getArea());
        property.setRoomCount(request.getRoomCount());

        // Obsługa zagnieżdżonego obiektu Address
        Address address = property.getAddress();
        if (address == null) {
            address = new Address();
        }
        address.setCity(request.getAddress().getCity());
        address.setStreet(request.getAddress().getStreet());
        address.setZipCode(request.getAddress().getZipCode());
        address.setHouseNumber(request.getAddress().getHouseNumber());

        property.setAddress(address);

        if (request.getIsPromoted() != null) {
            property.setPromoted(request.getIsPromoted());
        }
        if (request.getIsActive() != null) {
            property.setActive(request.getIsActive());
        }

        // Walidacja i przypisanie nowego najemcy po emailu
        User nextTenant = null;
        if (request.getTenantEmail() != null && !request.getTenantEmail().isBlank()) {
            nextTenant = userRepository.findByEmail(request.getTenantEmail())
                    .orElseThrow(() -> new RuntimeException(
                            "Nie znaleziono użytkownika o emailu: " + request.getTenantEmail()));
            if (nextTenant.getId().equals(property.getOwner().getId())) {
                throw new RuntimeException("Właściciel nie może być najemcą swojego mieszkania.");
            }
        }

        // Jeśli to aktualizacja istniejącej nieruchomości, obsłuż historię zmian najemców
        if (property.getId() != null) {
            handleTenantHistory(property, nextTenant);
        }

        property.setTenant(nextTenant);
    }

    private PropertyEventDto mapToEventDto(PropertyEvent event) {
        return PropertyEventDto.builder()
                .id(event.getId())
                .type(event.getType())
                .startDate(event.getStartDate())
                .endDate(event.getEndDate())
                .description(event.getDescription())
                .userEmail(event.getUser() != null ? event.getUser().getEmail() : null)
                .userFullName(
                        event.getUser() != null ? event.getUser().getFirstName() + " " + event.getUser().getLastName()
                                : null)
                .build();
    }

    public PropertyDto mapToDto(Property property) {
        AddressDto addressDto = null;
        if (property.getAddress() != null) {
            addressDto = AddressDto.builder()
                    .city(property.getAddress().getCity())
                    .street(property.getAddress().getStreet())
                    .zipCode(property.getAddress().getZipCode())
                    .houseNumber(property.getAddress().getHouseNumber())
                    .build();
        }

        // Wybór głównego zdjęcia (jeśli brak oznaczonego jako main, weź pierwsze z listy)
        String mainImageUrl = null;
        if (property.getImages() != null && !property.getImages().isEmpty()) {
            mainImageUrl = property.getImages().stream()
                    .filter(Image::isMain)
                    .findFirst()
                    .map(Image::getUrl)
                    .orElse(property.getImages().get(0).getUrl());
        }

        return PropertyDto.builder()
                .id(property.getId())
                .title(property.getTitle())
                .description(property.getDescription())
                .price(property.getPrice())
                .area(property.getArea())
                .roomCount(property.getRoomCount())
                .address(addressDto)
                .ownerEmail(property.getOwner().getEmail())
                .tenantEmail(property.getTenant() != null ? property.getTenant().getEmail() : null)
                .isPromoted(property.isPromoted())
                .isActive(property.isActive())
                .averageRating(property.getAverageRating() != null ? property.getAverageRating() : 0.0)
                .mainImageUrl(mainImageUrl)
                .propertyGroupId(property.getPropertyGroup() != null ? property.getPropertyGroup().getId() : null)
                .build();
    }
}