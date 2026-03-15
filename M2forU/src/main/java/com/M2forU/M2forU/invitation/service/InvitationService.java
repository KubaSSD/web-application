package com.M2forU.M2forU.invitation.service;

import com.M2forU.M2forU.invitation.dto.InvitationDto;
import com.M2forU.M2forU.invitation.dto.InvitationListResponse;
import com.M2forU.M2forU.invitation.dto.InvitationRequest;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import com.M2forU.M2forU.invitation.model.Invitation;
import com.M2forU.M2forU.invitation.model.InvitationStatus;
import com.M2forU.M2forU.invitation.repository.InvitationRepository;
import com.M2forU.M2forU.property.model.Property;
import com.M2forU.M2forU.property.repository.PropertyRepository;
import com.M2forU.M2forU.user.model.User;
import com.M2forU.M2forU.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serwis obsługujący proces składania ofert najmu (Invitation) pomiędzy najemcą a właścicielem.
 *
 * Zarządza cyklem życia zgłoszenia: od wysłania prośby przez najemcę,
 * przez akceptację/odrzucenie przez właściciela, aż po finalizację przypisania najemcy do mieszkania.
 */
@Service
@RequiredArgsConstructor
public class InvitationService {

    private final InvitationRepository invitationRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;

    /**
     * Tworzy nowe zgłoszenie chęci wynajmu mieszkania przez zalogowanego użytkownika.
     *
     * Metoda przeprowadza szereg walidacji:
     * - Sprawdza dostępność mieszkania.
     * - Uniemożliwia wynajem własnego mieszkania.
     * - Blokuje możliwość wysłania zduplikowanego zgłoszenia.
     *
     * @param request Obiekt zawierający ID nieruchomości, której dotyczy zgłoszenie.
     * @param tenantEmail Adres email użytkownika składającego ofertę (pobierany z kontekstu bezpieczeństwa).
     * @return Standardowa odpowiedź API potwierdzająca wysłanie zgłoszenia.
     */
    public APIResponseDto applyForRental(InvitationRequest request, String tenantEmail) {
        Property property = propertyRepository.findById(request.getPropertyId())
                .orElseThrow(() -> new RuntimeException("Nie znaleziono mieszkania"));

        // Blokada, jeśli mieszkanie jest już zajęte
        if (property.getTenant() != null) {
            throw new RuntimeException("To mieszkanie jest już wynajęte");
        }

        User tenant = userRepository.findByEmail(tenantEmail)
                .orElseThrow(() -> new RuntimeException("Błąd użytkownika"));

        User owner = property.getOwner();

        // Walidacja logiczna: Właściciel nie może być swoim najemcą
        if (tenant.getId().equals(owner.getId())) {
            throw new RuntimeException("Nie możesz wynająć własnego mieszkania");
        }

        // Sprawdzenie, czy ten użytkownik już wcześniej aplikował o to mieszkanie i zgłoszenie jest aktywne
        boolean alreadyApplied = invitationRepository.findByPropertyIdOrderByCreatedAtDesc(property.getId()).stream()
                .anyMatch(inv -> inv.getSender().getId().equals(tenant.getId())
                        && inv.getStatus() == InvitationStatus.PENDING);

        if (alreadyApplied) {
            throw new RuntimeException("Już wysłałeś zgłoszenie do tego mieszkania");
        }

        Invitation invitation = Invitation.builder()
                .property(property)
                .sender(tenant)
                .receiver(owner)
                .status(InvitationStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        invitationRepository.save(invitation);

        return APIResponseDto.builder()
                .message("Zgłoszenie wysłane do właściciela")
                .status(HttpStatus.OK)
                .build();
    }

    /**
     * Akceptuje wybrane zgłoszenie i finalizuje proces wynajmu dla danej nieruchomości.
     *
     * WAŻNE: Ta operacja powoduje skutki uboczne:
     * 1. Przypisuje nadawcę zgłoszenia jako najemcę w encji Property.
     * 2. Usuwa WSZYSTKIE zgłoszenia (Invitation) powiązane z tą nieruchomością (czyszczenie historii po wynajęciu).
     *
     * @param invitationId ID akceptowanego zgłoszenia.
     * @param ownerEmail Email właściciela akceptującego zgłoszenie.
     * @return Informacja o sukcesie operacji.
     */
    @Transactional
    public APIResponseDto acceptInvitation(Long invitationId, String ownerEmail) {
        Invitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono zgłoszenia"));

        if (!invitation.getReceiver().getEmail().equals(ownerEmail)) {
            throw new RuntimeException("Nie masz uprawnień do zaakceptowania tego zgłoszenia");
        }

        if (invitation.getStatus() != InvitationStatus.PENDING) {
            throw new RuntimeException("Zgłoszenie nie jest aktywne");
        }

        Property property = invitation.getProperty();

        // Ochrona przed nadpisaniem istniejącego najemcy
        if (property.getTenant() != null) {
            throw new RuntimeException("To mieszkanie ma już przypisanego najemcę!");
        }

        // Przypisanie najemcy do nieruchomości
        property.setTenant(invitation.getSender());
        propertyRepository.save(property);

        // Czyszczenie wszystkich zgłoszeń dla tej nieruchomości, ponieważ została już wynajęta
        List<Invitation> allInvitations = invitationRepository.findByPropertyIdOrderByCreatedAtDesc(property.getId());
        invitationRepository.deleteAll(allInvitations);

        return APIResponseDto.builder()
                .message("Zaakceptowano zgłoszenie. Wszystkie zaproszenia zostały usunięte.")
                .status(HttpStatus.OK)
                .build();
    }

    /**
     * Usuwa wybrane zgłoszenie z bazy danych.
     *
     * Operacja dozwolona zarówno dla nadawcy (wycofanie oferty), jak i odbiorcy (usunięcie z listy).
     *
     * @param invitationId ID zgłoszenia do usunięcia.
     * @param email Email użytkownika żądającego usunięcia.
     */
    @Transactional
    public APIResponseDto deleteInvitation(Long invitationId, String email) {
        Invitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono zgłoszenia"));

        boolean isSender = invitation.getSender().getEmail().equals(email);
        boolean isReceiver = invitation.getReceiver().getEmail().equals(email);

        if (!isSender && !isReceiver) {
            throw new RuntimeException("Brak uprawnień do usunięcia tego zgłoszenia");
        }

        invitationRepository.delete(invitation);

        return APIResponseDto.builder()
                .message("Zgłoszenie zostało usunięte")
                .status(HttpStatus.OK)
                .build();
    }

    /**
     * Odrzuca zgłoszenie najemcy, zmieniając jego status na REJECTED.
     * W przeciwieństwie do usunięcia, rekord pozostaje w bazie danych.
     *
     * @param invitationId ID odrzucanego zgłoszenia.
     * @param ownerEmail Email właściciela wykonującego akcję.
     */
    public APIResponseDto rejectInvitation(Long invitationId, String ownerEmail) {
        Invitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono zgłoszenia"));

        if (!invitation.getReceiver().getEmail().equals(ownerEmail)) {
            throw new RuntimeException("Nie masz uprawnień");
        }

        invitation.setStatus(InvitationStatus.REJECTED);
        invitationRepository.save(invitation);

        return APIResponseDto.builder()
                .message("Odrzucono zgłoszenie")
                .status(HttpStatus.OK)
                .build();
    }

    /**
     * Pobiera listę wszystkich zgłoszeń (ofert najmu) dla konkretnej nieruchomości.
     * Metoda dostępna tylko dla właściciela danej nieruchomości.
     *
     * @param propertyId ID nieruchomości.
     * @param ownerEmail Email właściciela żądającego danych.
     * @return Lista DTO z danymi kandydatów (imię, nazwisko, telefon, data zgłoszenia).
     */
    public InvitationListResponse getInvitationsForProperty(Long propertyId, String ownerEmail) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono nieruchomości"));

        if (!property.getOwner().getEmail().equals(ownerEmail)) {
            throw new RuntimeException("Nie masz uprawnień do przeglądania zgłoszeń dla tego mieszkania");
        }

        List<Invitation> invitations = invitationRepository.findByPropertyIdOrderByCreatedAtDesc(propertyId);

        List<InvitationDto> invitationDtos = invitations.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return InvitationListResponse.builder()
                .status(HttpStatus.OK)
                .message("Pobrano zgłoszenia dla mieszkania")
                .invitations(invitationDtos)
                .build();
    }

    /**
     * Pomocnicza metoda mapująca encję Invitation na prosty obiekt DTO.
     */
    private InvitationDto mapToDto(Invitation invitation) {
        return InvitationDto.builder()
                .id(invitation.getId())
                .firstName(invitation.getSender().getFirstName())
                .lastName(invitation.getSender().getLastName())
                .phoneNumber(invitation.getSender().getPhoneNumber())
                .sentAt(invitation.getCreatedAt())
                .build();
    }
}