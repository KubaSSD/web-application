package com.M2forU.M2forU.invitation.controller;

import com.M2forU.M2forU.invitation.dto.InvitationListResponse;
import com.M2forU.M2forU.invitation.dto.InvitationRequest;
import com.M2forU.M2forU.invitation.service.InvitationService;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/**
 * Kontroler REST API obsługujący operacje związane z zaproszeniami (ofertami najmu).
 *
 * Udostępnia punkty końcowe dla:
 * - Najemców: składanie ofert (aplikowanie o mieszkanie), usuwanie własnych zgłoszeń.
 * - Właścicieli: przeglądanie listy chętnych, akceptacja lub odrzucanie ofert.
 *
 * Wszystkie metody wymagają uwierzytelnionego użytkownika (Principal).
 */
@RestController
@RequestMapping("/api/invitations")
@RequiredArgsConstructor
public class InvitationController {

    private final InvitationService invitationService;

    /**
     * Punkt końcowy umożliwiający najemcy wysłanie zgłoszenia chęci wynajmu konkretnego mieszkania.
     *
     * @param request Obiekt DTO zawierający ID nieruchomości.
     * @param connectedUser Zalogowany użytkownik (najemca) składający ofertę.
     * @return Potwierdzenie wysłania zgłoszenia.
     */
    @PostMapping("/apply")
    public ResponseEntity<APIResponseDto> applyForRental(
            @RequestBody InvitationRequest request,
            Principal connectedUser
    ) {
        APIResponseDto response = invitationService.applyForRental(request, connectedUser.getName());
        return new ResponseEntity<>(response, response.getStatus());
    }

    /**
     * Pobiera listę wszystkich aktywnych zgłoszeń (aplikacji) dla wskazanej nieruchomości.
     * Endpoint dostępny wyłącznie dla właściciela danej nieruchomości.
     *
     * @param propertyId ID nieruchomości, dla której pobieramy zgłoszenia.
     * @param connectedUser Zalogowany użytkownik (weryfikacja czy jest właścicielem).
     * @return Lista kandydatów wraz z ich danymi kontaktowymi.
     */
    @GetMapping("/property/{propertyId}")
    public ResponseEntity<InvitationListResponse> getInvitationsForProperty(
            @PathVariable Long propertyId,
            Principal connectedUser
    ) {
        InvitationListResponse response = invitationService.getInvitationsForProperty(
                propertyId,
                connectedUser.getName()
        );
        return new ResponseEntity<>(response, response.getStatus());
    }

    /**
     * Akceptuje wybrane zgłoszenie najmu.
     * Operacja ta skutkuje przypisaniem najemcy do mieszkania i zamknięciem procesu rekrutacji.
     *
     * @param invitationId ID zgłoszenia, które ma zostać zaakceptowane.
     * @param connectedUser Zalogowany użytkownik (musi być właścicielem mieszkania).
     * @return Status operacji.
     */
    @PatchMapping("/{invitationId}/accept")
    public ResponseEntity<APIResponseDto> acceptInvitation(
            @PathVariable Long invitationId,
            Principal connectedUser
    ) {
        APIResponseDto response = invitationService.acceptInvitation(invitationId, connectedUser.getName());
        return new ResponseEntity<>(response, response.getStatus());
    }

    /**
     * Odrzuca wybrane zgłoszenie.
     * Zgłoszenie zmienia status na odrzucone, ale pozostaje w historii (w bazie danych).
     *
     * @param invitationId ID zgłoszenia do odrzucenia.
     * @param connectedUser Zalogowany użytkownik (właściciel).
     * @return Status operacji.
     */
    @PatchMapping("/{invitationId}/reject")
    public ResponseEntity<APIResponseDto> rejectInvitation(
            @PathVariable Long invitationId,
            Principal connectedUser
    ) {
        APIResponseDto response = invitationService.rejectInvitation(invitationId, connectedUser.getName());
        return new ResponseEntity<>(response, response.getStatus());
    }

    /**
     * Usuwa zgłoszenie z systemu.
     * Może być wywołane przez nadawcę (wycofanie oferty) lub odbiorcę (usunięcie z listy).
     *
     * @param invitationId ID zgłoszenia do usunięcia.
     * @param connectedUser Zalogowany użytkownik wykonujący akcję.
     * @return Status operacji.
     */
    @DeleteMapping("/{invitationId}")
    public ResponseEntity<APIResponseDto> deleteInvitation(
            @PathVariable Long invitationId,
            Principal connectedUser
    ) {
        APIResponseDto response = invitationService.deleteInvitation(invitationId, connectedUser.getName());
        return new ResponseEntity<>(response, response.getStatus());
    }
}