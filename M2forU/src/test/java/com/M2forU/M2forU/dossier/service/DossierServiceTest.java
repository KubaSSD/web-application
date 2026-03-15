package com.M2forU.M2forU.dossier.service;

import com.M2forU.M2forU.dossier.dto.DossierResponse;
import com.M2forU.M2forU.dossier.model.Document;
import com.M2forU.M2forU.dossier.repository.DocumentRepository;
import com.M2forU.M2forU.property.model.Property;
import com.M2forU.M2forU.property.repository.PropertyRepository;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DossierServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private PropertyRepository propertyRepository;

    @InjectMocks
    private DossierService dossierService;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        // Symulujemy wstrzyknięcie wartości z application.properties
        ReflectionTestUtils.setField(dossierService, "uploadDir", tempDir.toString());
        // Wywołujemy init(), aby serwis ustawił podkatalog 'dossier'
        dossierService.init();
    }

    @Test
    void uploadDocument_ShouldSaveFile_WhenPdfIsUploaded() throws IOException {
        Long propertyId = 1L;
        MockMultipartFile file = new MockMultipartFile(
                "file", "contract.pdf", MediaType.APPLICATION_PDF_VALUE, "dummy content".getBytes()
        );
        Property property = new Property();
        property.setId(propertyId);

        when(propertyRepository.findById(propertyId)).thenReturn(Optional.of(property));
        when(documentRepository.save(any(Document.class))).thenAnswer(i -> i.getArgument(0));

        APIResponseDto response = dossierService.uploadDocument(propertyId, file);

        assertEquals(HttpStatus.CREATED, response.getStatus());

        ArgumentCaptor<Document> docCaptor = ArgumentCaptor.forClass(Document.class);
        verify(documentRepository).save(docCaptor.capture());
        Document savedDoc = docCaptor.getValue();

        assertEquals("contract.pdf", savedDoc.getOriginalFilename());
        // Sprawdzamy czy URL pasuje do nowej struktury (/images/dossier/...)
        assertTrue(savedDoc.getUrl().contains("/images/dossier/"));
        assertTrue(savedDoc.getStorageFileName().endsWith(".pdf"));
    }

    @Test
    void uploadDocument_ShouldThrowException_WhenExtensionIsInvalid() {
        Long propertyId = 1L;
        MockMultipartFile file = new MockMultipartFile(
                "file", "malware.exe", MediaType.APPLICATION_OCTET_STREAM_VALUE, "exec".getBytes()
        );
        Property property = new Property();
        when(propertyRepository.findById(propertyId)).thenReturn(Optional.of(property));

        assertThrows(SecurityException.class, () -> dossierService.uploadDocument(propertyId, file));
        verify(documentRepository, never()).save(any());
    }

    @Test
    void getDossier_ShouldReturnListOfDocuments() {
        Long propertyId = 1L;
        // Tworzymy dokument ręcznie (zakładamy, że encja ma settery)
        Document doc = new Document();
        doc.setId(10L);
        doc.setOriginalFilename("umowa.pdf");
        doc.setUrl("/url");
        doc.setUploadDate(LocalDateTime.now());

        when(documentRepository.findByPropertyId(propertyId)).thenReturn(List.of(doc));

        DossierResponse response = dossierService.getDossier(propertyId);

        assertEquals(HttpStatus.OK, response.getStatus());
        assertEquals(1, response.getDocuments().size());
        assertEquals("umowa.pdf", response.getDocuments().get(0).getName());
    }

    @Test
    void deleteDocument_ShouldRemoveFileAndDatabaseEntry() throws IOException {
        Long docId = 10L;
        String storageName = "uuid-test.pdf";

        // Serwis szuka plików w podfolderze "dossier", więc musimy go utworzyć w teście
        Path dossierDir = tempDir.resolve("dossier");
        if (!Files.exists(dossierDir)) {
            Files.createDirectories(dossierDir);
        }
        Path createdFile = dossierDir.resolve(storageName);
        Files.createFile(createdFile);

        Document doc = new Document();
        doc.setId(docId);
        doc.setStorageFileName(storageName);
        doc.setUrl("/images/dossier/" + storageName);

        when(documentRepository.findById(docId)).thenReturn(Optional.of(doc));

        APIResponseDto response = dossierService.deleteDocument(docId);

        assertEquals(HttpStatus.OK, response.getStatus());
        verify(documentRepository).delete(doc);

        // Sprawdzamy czy plik zniknął z dysku
        assertFalse(Files.exists(createdFile));
    }
}