package com.M2forU.M2forU.shared.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.http.HttpStatus;

/**
 * Data Transfer Object (DTO) służący do standaryzacji odpowiedzi HTTP w całej aplikacji.
 *
 * Klasa ta jest używana jako bazowy lub opakowujący obiekt odpowiedzi, pozwalając na
 * spójne zwracanie komunikatów, statusów HTTP oraz kodów błędów (jeśli wystąpią)
 * we wszystkich kontrolerach.
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class APIResponseDto {

    /**
     * Czytelna wiadomość dla klienta API (np. "Operacja zakończona sukcesem" lub opis błędu).
     */
    private String message;

    /**
     * Status HTTP odpowiedzi (np. HttpStatus.OK, HttpStatus.BAD_REQUEST).
     * Służy do programistycznej weryfikacji wyniku operacji przez klienta.
     */
    private HttpStatus status;

    /**
     * Wewnętrzny kod błędu lub statusu specyficzny dla aplikacji.
     *
     * Może być wykorzystywany przez frontend do mapowania konkretnych scenariuszy błędów
     * (np. 1001 dla "Nieprawidłowe hasło", 2005 dla "Brak środków na koncie"),
     * niezależnie od ogólnego statusu HTTP.
     */
    private int errorCode;
}