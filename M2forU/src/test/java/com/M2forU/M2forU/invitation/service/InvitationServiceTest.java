package com.M2forU.M2forU.invitation.service;

import com.M2forU.M2forU.invitation.dto.InvitationListResponse;
import com.M2forU.M2forU.invitation.dto.InvitationRequest;
import com.M2forU.M2forU.invitation.model.Invitation;
import com.M2forU.M2forU.invitation.model.InvitationStatus;
import com.M2forU.M2forU.invitation.repository.InvitationRepository;
import com.M2forU.M2forU.property.model.Property;
import com.M2forU.M2forU.property.repository.PropertyRepository;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import com.M2forU.M2forU.user.model.User;
import com.M2forU.M2forU.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvitationServiceTest {

    @Mock private InvitationRepository invitationRepository;
    @Mock private PropertyRepository propertyRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private InvitationService invitationService;

    @Test
    void should_CreateInvitation_When_TenantApplies() {
        Long propertyId = 1L;
        String tenantEmail = "tenant@test.com";
        String ownerEmail = "owner@test.com";

        User tenant = new User();
        tenant.setId(10L);
        tenant.setEmail(tenantEmail);

        User owner = new User();
        owner.setId(20L);
        owner.setEmail(ownerEmail);

        Property property = new Property();
        property.setId(propertyId);
        property.setOwner(owner);

        InvitationRequest request = new InvitationRequest(propertyId);

        when(propertyRepository.findById(propertyId)).thenReturn(Optional.of(property));
        when(userRepository.findByEmail(tenantEmail)).thenReturn(Optional.of(tenant));
        when(invitationRepository.findByPropertyIdOrderByCreatedAtDesc(propertyId)).thenReturn(Collections.emptyList());

        APIResponseDto response = invitationService.applyForRental(request, tenantEmail);

        assertEquals(HttpStatus.OK, response.getStatus());
        verify(invitationRepository, times(1)).save(any(Invitation.class));
    }

    @Test
    void should_AcceptInvitation_When_OwnerAccepts() {
        Long invitationId = 100L;
        String ownerEmail = "owner@test.com";

        User owner = new User();
        owner.setId(20L);
        owner.setEmail(ownerEmail);

        User tenant = new User();
        tenant.setId(10L);
        tenant.setEmail("tenant@test.com");

        Property property = new Property();
        property.setId(1L);
        property.setOwner(owner);

        Invitation invitation = Invitation.builder()
                .id(invitationId)
                .property(property)
                .sender(tenant)
                .receiver(owner)
                .status(InvitationStatus.PENDING)
                .build();

        when(invitationRepository.findById(invitationId)).thenReturn(Optional.of(invitation));
        when(invitationRepository.findByPropertyIdOrderByCreatedAtDesc(property.getId()))
                .thenReturn(List.of(invitation));

        APIResponseDto response = invitationService.acceptInvitation(invitationId, ownerEmail);

        assertEquals(HttpStatus.OK, response.getStatus());
        assertEquals(tenant, property.getTenant());

        verify(propertyRepository, times(1)).save(property);
        verify(invitationRepository, times(1)).deleteAll(anyList());
    }

    @Test
    void should_ReturnInvitationsForProperty_When_OwnerRequests() {
        Long propertyId = 1L;
        String ownerEmail = "owner@test.com";

        User owner = new User();
        owner.setEmail(ownerEmail);

        User tenant = new User();
        tenant.setEmail("tenant@test.com");
        tenant.setFirstName("Jan");
        tenant.setLastName("Kowalski");
        tenant.setPhoneNumber("123456789");

        Property property = new Property();
        property.setId(propertyId);
        property.setOwner(owner);
        property.setTitle("Test Property");

        Invitation invitation = Invitation.builder()
                .id(10L)
                .property(property)
                .sender(tenant)
                .receiver(owner)
                .status(InvitationStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        when(propertyRepository.findById(propertyId)).thenReturn(Optional.of(property));
        when(invitationRepository.findByPropertyIdOrderByCreatedAtDesc(propertyId))
                .thenReturn(List.of(invitation));

        InvitationListResponse response = invitationService.getInvitationsForProperty(propertyId, ownerEmail);

        assertEquals(HttpStatus.OK, response.getStatus());
        assertEquals(1, response.getInvitations().size());

        var dto = response.getInvitations().get(0);
        assertEquals("Jan", dto.getFirstName());
        assertEquals("123456789", dto.getPhoneNumber());
    }
}