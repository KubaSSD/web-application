package com.M2forU.M2forU.gallery.service;

import com.M2forU.M2forU.gallery.dto.GalleryResponse;
import com.M2forU.M2forU.gallery.dto.ImageDto;
import com.M2forU.M2forU.gallery.model.Image;
import com.M2forU.M2forU.gallery.repository.ImageRepository;
import com.M2forU.M2forU.property.model.Property;
import com.M2forU.M2forU.property.repository.PropertyRepository;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Serwis zarządzający galerią zdjęć nieruchomości.
 *
 * Odpowiada za:
 * - Fizyczny zapis i usuwanie plików graficznych na serwerze (w katalogu skonfigurowanym w properties).
 * - Zarządzanie metadanymi zdjęć w bazie danych.
 * - Weryfikację uprawnień (tylko właściciel może zarządzać zdjęciami swojej nieruchomości).
 * - Walidację formatów plików.
 */
@Service
@RequiredArgsConstructor
public class GalleryService {

    private final ImageRepository imageRepository;
    private final PropertyRepository propertyRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    private Path rootLocation;

    // Lista dozwolonych rozszerzeń plików graficznych
    private final List<String> ALLOWED_EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "gif", "bmp", "webp");

    /**
     * Inicjalizacja ścieżki zapisu plików po wstrzyknięciu zależności.
     */
    @PostConstruct
    public void init() {
        this.rootLocation = Paths.get(uploadDir);
    }

    /**
     * Przesyła nowe zdjęcie do galerii nieruchomości.
     *
     * Proces obejmuje:
     * 1. Walidację pliku (czy nie jest pusty, czy ma poprawne rozszerzenie).
     * 2. Sprawdzenie uprawnień użytkownika (czy jest właścicielem).
     * 3. Zapis pliku na dysku pod unikalną nazwą (UUID) w celu uniknięcia kolizji.
     * 4. Zapis metadanych w bazie danych.
     *
     * Logika biznesowa:
     * - Jeśli to pierwsze zdjęcie dla danej nieruchomości, automatycznie staje się zdjęciem głównym (isMain = true).
     *
     * Mechanizm bezpieczeństwa:
     * - W bloku catch usuwamy fizyczny plik, jeśli zapis do bazy danych się nie powiedzie,
     * aby zachować spójność między dyskiem a bazą.
     *
     * @param propertyId ID nieruchomości, do której dodajemy zdjęcie.
     * @param file Przesyłany plik (MultipartFile).
     * @param email Email zalogowanego użytkownika (weryfikacja uprawnień).
     * @throws IOException W przypadku błędu zapisu na dysku.
     */
    @Transactional
    public APIResponseDto uploadImage(Long propertyId, MultipartFile file, String email) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Cannot store empty file.");
        }

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        if (!property.getOwner().getEmail().equals(email)) {
            throw new SecurityException("Nie masz uprawnień do dodawania zdjęć do tej nieruchomości.");
        }

        if (!Files.exists(rootLocation)) {
            Files.createDirectories(rootLocation);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "jpg";

        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        }

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new SecurityException("Invalid file extension. Only images are allowed.");
        }

        // Generowanie unikalnej nazwy pliku
        String uniqueFileName = UUID.randomUUID().toString() + "." + extension;
        Path destinationPath = rootLocation.resolve(uniqueFileName).normalize();

        // Security check: zapobieganie Path Traversal
        if (!destinationPath.startsWith(rootLocation)) {
            throw new SecurityException("Cannot store file outside current directory.");
        }

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, destinationPath, StandardCopyOption.REPLACE_EXISTING);
        }

        String fileUrl = "/images/" + uniqueFileName;

        Image image = new Image();
        image.setUrl(fileUrl);
        image.setProperty(property);

        // Automatyczne ustawienie zdjęcia głównego, jeśli galeria jest pusta
        boolean hasImages = !imageRepository.findByPropertyId(propertyId).isEmpty();
        image.setMain(!hasImages);

        try {
            imageRepository.save(image);
        } catch (Exception e) {
            // Rollback: usuń plik, jeśli zapis do bazy się nie powiódł
            Files.deleteIfExists(destinationPath);
            throw e;
        }

        return APIResponseDto.builder()
                .status(HttpStatus.CREATED)
                .message("Image uploaded successfully")
                .build();
    }

    /**
     * Pobiera całą galerię zdjęć dla danej nieruchomości.
     *
     * @param propertyId ID nieruchomości.
     * @return Lista obiektów DTO reprezentujących zdjęcia.
     */
    public GalleryResponse getGallery(Long propertyId) {
        List<ImageDto> images = imageRepository.findByPropertyId(propertyId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return GalleryResponse.builder()
                .status(HttpStatus.OK)
                .images(images)
                .message("Gallery retrieved successfully")
                .build();
    }

    /**
     * Usuwa zdjęcie z systemu (zarówno z bazy danych, jak i z fizycznego dysku).
     *
     * Operacja wymaga uprawnień właściciela nieruchomości.
     * Usunięcie pliku z dysku jest wykonywane w bloku try-catch, aby błąd I/O nie przerywał transakcji bazodanowej,
     * chociaż w idealnym scenariuszu oba usunięcia powinny się powieść.
     *
     * @param imageId ID zdjęcia do usunięcia.
     * @param email Email użytkownika żądającego usunięcia.
     */
    @Transactional
    public APIResponseDto deleteImage(Long imageId, String email) {
        Image image = imageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image not found"));

        if (!image.getProperty().getOwner().getEmail().equals(email)) {
            throw new SecurityException("Nie masz uprawnień do usunięcia tego zdjęcia.");
        }

        try {
            String filename = Paths.get(image.getUrl()).getFileName().toString();
            if (!Files.exists(rootLocation)) {
                Files.createDirectories(rootLocation);
            }
            Path filePath = rootLocation.resolve(filename).normalize();
            if (filePath.startsWith(rootLocation)) {
                Files.deleteIfExists(filePath);
            }
        } catch (IOException e) {
            e.printStackTrace(); // Logowanie błędu usuwania pliku (nie przerywa usunięcia z DB)
        }
        imageRepository.delete(image);

        return APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Image deleted successfully")
                .build();
    }

    /**
     * Mapuje encję Image na obiekt ImageDto.
     */
    private ImageDto mapToDto(Image image) {
        return ImageDto.builder()
                .id(image.getId())
                .url(image.getUrl())
                .isMain(image.isMain())
                .build();
    }
}