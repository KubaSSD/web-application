package com.M2forU.M2forU.dossier.service;

import com.M2forU.M2forU.dossier.dto.DocumentDto;
import com.M2forU.M2forU.dossier.dto.DossierResponse;
import com.M2forU.M2forU.dossier.model.Document;
import com.M2forU.M2forU.dossier.repository.DocumentRepository;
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
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Serwis do zarządzania dokumentacją (Dossier) nieruchomości.
 *
 * Różni się od galerii zdjęć (GalleryService) tym, że obsługuje szerszy zakres formatów plików
 * (np. PDF, DOCX) i składuje je w dedykowanym podkatalogu.
 * Odpowiada za cykl życia dokumentów: upload, pobieranie listy, fizyczne usuwanie plików.
 */
@Service
@RequiredArgsConstructor
public class DossierService {

    private final DocumentRepository documentRepository;
    private final PropertyRepository propertyRepository;

    @Value("${file.upload-dir}")
    private String uploadDir;

    private Path rootLocation;

    // Lista dozwolonych rozszerzeń dla dokumentów (szersza niż dla zdjęć)
    private final List<String> ALLOWED_EXTENSIONS = Arrays.asList("pdf", "doc", "docx", "txt", "jpg", "png", "jpeg");

    /**
     * Metoda inicjalizacyjna uruchamiana automatycznie po starcie kontekstu Springa.
     *
     * Tworzy dedykowany podkatalog "dossier" wewnątrz głównego katalogu uploadu,
     * jeśli jeszcze on nie istnieje. Gwarantuje to poprawną strukturę plików przed pierwszym zapisem.
     */
    @PostConstruct
    public void init() {
        try {
            this.rootLocation = Paths.get(uploadDir).resolve("dossier");
            if (!Files.exists(rootLocation)) {
                Files.createDirectories(rootLocation);
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize dossier storage", e);
        }
    }

    /**
     * Przesyła nowy dokument do dossier nieruchomości.
     *
     * Procedura:
     * 1. Walidacja pliku (pustość, rozszerzenie).
     * 2. Generowanie bezpiecznej, unikalnej nazwy pliku (UUID), aby uniknąć nadpisywania plików o tej samej nazwie.
     * 3. Zapis fizyczny pliku w podkatalogu "dossier".
     * 4. Zapis metadanych w bazie danych.
     *
     * Bezpieczeństwo:
     * - Sprawdza "Path Traversal" (czy ścieżka nie wykracza poza dozwolony katalog).
     * - Stosuje mechanizm kompensacji (rollback): jeśli zapis do bazy się nie uda, fizyczny plik jest usuwany.
     *
     * @param propertyId ID nieruchomości.
     * @param file Przesyłany plik.
     * @throws IOException W przypadku błędu operacji na plikach.
     */
    @Transactional
    public APIResponseDto uploadDocument(Long propertyId, MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Cannot store empty file.");
        }

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        // Upewnienie się, że katalog istnieje (podwójne zabezpieczenie poza @PostConstruct)
        if (!Files.exists(rootLocation)) {
            Files.createDirectories(rootLocation);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "pdf"; // Domyślne rozszerzenie w razie braku

        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        }

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new SecurityException("Invalid file extension. Allowed: PDF, DOC, DOCX, TXT, Images.");
        }

        String uniqueFileName = UUID.randomUUID().toString() + "." + extension;
        Path destinationPath = rootLocation.resolve(uniqueFileName).normalize();

        // Ochrona przed Path Traversal
        if (!destinationPath.startsWith(rootLocation)) {
            throw new SecurityException("Cannot store file outside current directory.");
        }

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, destinationPath, StandardCopyOption.REPLACE_EXISTING);
        }

        // Budowanie URL dostępu publicznego (mapowanie w konfiguracji serwera plików statycznych)
        String fileUrl = "/images/dossier/" + uniqueFileName;

        Document document = new Document();
        document.setOriginalFilename(originalFilename);
        document.setStorageFileName(uniqueFileName);
        document.setUrl(fileUrl);
        document.setUploadDate(LocalDateTime.now());
        document.setProperty(property);

        try {
            documentRepository.save(document);
        } catch (Exception e) {
            // Rollback operacji plikowej w przypadku błędu bazy danych
            Files.deleteIfExists(destinationPath);
            throw e;
        }

        return APIResponseDto.builder()
                .status(HttpStatus.CREATED)
                .message("Document uploaded successfully")
                .build();
    }

    /**
     * Pobiera listę dokumentów dostępnych w dossier danej nieruchomości.
     *
     * @param propertyId ID nieruchomości.
     * @return Lista obiektów DTO z informacjami o plikach.
     */
    public DossierResponse getDossier(Long propertyId) {
        List<DocumentDto> documents = documentRepository.findByPropertyId(propertyId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return DossierResponse.builder()
                .status(HttpStatus.OK)
                .message("Pobrano listę dokumentów")
                .documents(documents)
                .build();
    }

    /**
     * Usuwa dokument z systemu.
     *
     * Operacja jest nieodwracalna - usuwa zarówno wpis w bazie danych, jak i plik z dysku serwera.
     *
     * @param documentId ID dokumentu do usunięcia.
     */
    @Transactional
    public APIResponseDto deleteDocument(Long documentId) {
        documentRepository.findById(documentId).ifPresent(doc -> {
            try {
                Path filePath = rootLocation.resolve(doc.getStorageFileName()).normalize();
                if (filePath.startsWith(rootLocation)) {
                    Files.deleteIfExists(filePath);
                }
            } catch (IOException e) {
                e.printStackTrace(); // Logowanie błędu IO, ale kontynuacja usuwania z bazy
            }
            documentRepository.delete(doc);
        });

        return APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Document deleted successfully")
                .build();
    }

    /**
     * Mapowanie encji Document na DocumentDto.
     */
    private DocumentDto mapToDto(Document document) {
        return DocumentDto.builder()
                .id(document.getId())
                .name(document.getOriginalFilename())
                .url(document.getUrl())
                .uploadDate(document.getUploadDate())
                .build();
    }
}