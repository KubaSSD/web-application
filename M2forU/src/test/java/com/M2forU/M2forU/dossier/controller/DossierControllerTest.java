package com.M2forU.M2forU.dossier.controller;

import com.M2forU.M2forU.config.JwtService;
import com.M2forU.M2forU.dossier.dto.DocumentDto;
import com.M2forU.M2forU.dossier.dto.DossierResponse;
import com.M2forU.M2forU.dossier.service.DossierService;
import com.M2forU.M2forU.shared.dto.APIResponseDto;
import com.M2forU.M2forU.user.service.CustomUserDetailsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DossierController.class)
@AutoConfigureMockMvc(addFilters = false)
class DossierControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DossierService dossierService;

    // --- MOCKOWANIE SECURITY (Wymagane, by kontekst wstał) ---
    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;
    // ---------------------------------------------------------

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getDossier_ShouldReturnOkAndList() throws Exception {
        Long propertyId = 1L;
        DocumentDto docDto = DocumentDto.builder().id(1L).name("umowa.pdf").url("url").build();
        DossierResponse response = DossierResponse.builder()
                .status(HttpStatus.OK)
                .documents(List.of(docDto))
                .build();

        when(dossierService.getDossier(propertyId)).thenReturn(response);

        mockMvc.perform(get("/api/properties/{propertyId}/dossier", propertyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OK"))
                .andExpect(jsonPath("$.documents[0].name").value("umowa.pdf"));
    }

    @Test
    void uploadDocument_ShouldReturnCreated() throws Exception {
        Long propertyId = 1L;
        MockMultipartFile file = new MockMultipartFile(
                "file", "umowa.pdf", MediaType.APPLICATION_PDF_VALUE, "content".getBytes()
        );

        APIResponseDto apiResponse = APIResponseDto.builder()
                .status(HttpStatus.CREATED)
                .message("Document uploaded successfully")
                .build();

        when(dossierService.uploadDocument(eq(propertyId), any())).thenReturn(apiResponse);

        mockMvc.perform(multipart("/api/properties/{propertyId}/dossier", propertyId)
                        .file(file))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Document uploaded successfully"));
    }

    @Test
    void deleteDocument_ShouldReturnOk() throws Exception {
        Long documentId = 5L;
        APIResponseDto apiResponse = APIResponseDto.builder()
                .status(HttpStatus.OK)
                .message("Document deleted successfully")
                .build();

        when(dossierService.deleteDocument(documentId)).thenReturn(apiResponse);

        mockMvc.perform(delete("/api/properties/dossier/{documentId}", documentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Document deleted successfully"));
    }
}