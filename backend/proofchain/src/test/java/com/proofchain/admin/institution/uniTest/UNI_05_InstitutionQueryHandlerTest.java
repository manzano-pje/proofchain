package com.proofchain.admin.institution.uniTest;

import com.proofchain.admin.institution.application.query.ListAllInstitutionHandler;
import com.proofchain.admin.institution.application.query.ListOneInstitutionHandler;
import com.proofchain.admin.institution.domain.model.Institution;
import com.proofchain.admin.institution.infrastructure.repository.InstitutionRepository;
import com.proofchain.admin.institution.infrastructure.repository.storage.DownloadImageToRF2;
import com.proofchain.admin.institution.interfaces.dtos.response.InstitutionResponse;
import com.proofchain.shared.exception.NotFoundException;
import com.proofchain.shared.exception.messages.InstitutionMessages;
import com.proofchain.shared.security.SecurityUtils;
import com.proofchain.shared.util.TenantValidation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UNI_05_InstitutionQueryHandlerTest {

    @Mock private InstitutionRepository institutionRepository;
    @Mock private TenantValidation tenantValidation;
    @Mock private DownloadImageToRF2 downloadImageToRF2;
    @InjectMocks private ListOneInstitutionHandler listOneHandler;

    @Test
    @DisplayName("UNI_05.01 - Deve consultar instituição existente pelo CNPJ")
    void shouldReturnInstitutionByCnpj() {
        Institution institution = institution(10L, "Instituicao teste", "12345678000195");
        when(institutionRepository.findByCnpjAndDeletedAtIsNull(institution.getCnpj()))
                .thenReturn(Optional.of(institution));
        try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getInstitutionId).thenReturn(10L);

            InstitutionResponse response = listOneHandler.getOneinstitution(institution.getCnpj());

            assertAll(
                    () -> assertEquals(10L, response.id()),
                    () -> assertEquals(institution.getName(), response.name()),
                    () -> assertEquals(institution.getCnpj(), response.cnpj())
            );
            verify(tenantValidation).validateInstitution(10L);
        }
    }

    @Test
    @DisplayName("UNI_05.02 - Deve rejeitar consulta de CNPJ inexistente ou excluído")
    void shouldRejectUnknownOrDeletedCnpj() {
        when(institutionRepository.findByCnpjAndDeletedAtIsNull("12345678000195"))
                .thenReturn(Optional.empty());
        try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getInstitutionId).thenReturn(10L);

            NotFoundException exception = assertThrows(NotFoundException.class,
                    () -> listOneHandler.getOneinstitution("12345678000195"));

            assertEquals(InstitutionMessages.INSTITUTION_NOT_FOUND, exception.getMessage());
        }
    }

    @Test
    @DisplayName("UNI_05.03 - Deve retornar instituição atual com URLs de imagem assinadas")
    void shouldReturnCurrentInstitutionAndImageUrls() {
        Institution institution = institution(10L, "Instituicao teste", "12345678000195");
        institution.setLogoKey("logo.png");
        institution.setSignatureKey("signature.png");
        when(institutionRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(institution));
        when(downloadImageToRF2.generateDownloadUrl("logo.png")).thenReturn("https://assets/logo");
        when(downloadImageToRF2.generateDownloadUrl("signature.png")).thenReturn("https://assets/signature");
        try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getInstitutionId).thenReturn(10L);

            InstitutionResponse response = listOneHandler.getCurrentInstitution();

            assertAll(
                    () -> assertEquals("https://assets/logo", response.logoUrl()),
                    () -> assertEquals("https://assets/signature", response.signatureUrl())
            );
        }
    }

    @Test
    @DisplayName("UNI_05.04 - Deve retornar URLs nulas quando instituição não possui imagens")
    void shouldReturnNullImageUrlsWhenKeysAreMissing() {
        Institution institution = institution(10L, "Instituicao teste", "12345678000195");
        when(institutionRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(institution));
        when(downloadImageToRF2.generateDownloadUrl(null)).thenReturn(null);
        try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getInstitutionId).thenReturn(10L);

            InstitutionResponse response = listOneHandler.getCurrentInstitution();

            assertAll(
                    () -> assertNull(response.logoUrl()),
                    () -> assertNull(response.signatureUrl())
            );
            verify(downloadImageToRF2, times(2)).generateDownloadUrl(null);
        }
    }

    @Test
    @DisplayName("UNI_05.05 - Deve rejeitar consulta da instituição atual quando ela não existe")
    void shouldRejectMissingCurrentInstitution() {
        when(institutionRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.empty());
        try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getInstitutionId).thenReturn(10L);

            NotFoundException exception = assertThrows(NotFoundException.class,
                    () -> listOneHandler.getCurrentInstitution());

            assertEquals(InstitutionMessages.INSTITUTION_NOT_FOUND, exception.getMessage());
            verifyNoInteractions(downloadImageToRF2);
        }
    }

    @Test
    @DisplayName("UNI_05.06 - Deve listar instituições ativas e mapear respostas")
    void shouldListNonDeletedInstitutions() {
        Institution institution = institution(10L, "Instituicao teste", "12345678000195");
        institution.setLogoKey("logo-key");
        when(institutionRepository.findAllByDeletedAtIsNull()).thenReturn(List.of(institution));
        ListAllInstitutionHandler handler = new ListAllInstitutionHandler(institutionRepository, tenantValidation);
        try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getInstitutionId).thenReturn(10L);

            List<InstitutionResponse> responses = handler.getAllinstitution();

            assertEquals(1, responses.size());
            assertEquals("logo-key", responses.get(0).logoUrl());
            verify(tenantValidation).validateInstitution(10L);
        }
    }

    @Test
    @DisplayName("UNI_05.07 - Deve reportar lista vazia conforme o contrato atual")
    void shouldThrowNotFoundWhenInstitutionListIsEmpty() {
        when(institutionRepository.findAllByDeletedAtIsNull()).thenReturn(List.of());
        ListAllInstitutionHandler handler = new ListAllInstitutionHandler(institutionRepository, tenantValidation);
        try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getInstitutionId).thenReturn(10L);

            NotFoundException exception = assertThrows(NotFoundException.class,
                    handler::getAllinstitution);

            assertEquals(InstitutionMessages.INSTITUTION_NOT_FOUND, exception.getMessage());
        }
    }

    private Institution institution(Long id, String name, String cnpj) {
        Institution institution = new Institution();
        institution.setId(id);
        institution.setName(name);
        institution.setCnpj(cnpj);
        institution.setEmail("contato@example.com");
        institution.setActive(true);
        return institution;
    }
}