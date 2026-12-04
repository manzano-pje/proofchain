package com.proofchain.admin.institution.uniTest;

import com.proofchain.admin.institution.application.handler.UpdateInstitutionHandler;
import com.proofchain.admin.institution.domain.model.Institution;
import com.proofchain.admin.institution.infrastructure.repository.InstitutionRepository;
import com.proofchain.admin.institution.infrastructure.repository.storage.UploadImageToRF2;
import com.proofchain.admin.institution.interfaces.dtos.request.UpdateInstitutionRequest;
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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.services.s3.S3Client;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UNI_03_UpdateInstitutionHandlerTest {

    @Mock private S3Client s3Client;
    @Mock private UploadImageToRF2 uploadImage;
    @Mock private InstitutionRepository institutionRepository;
    @Mock private TenantValidation tenantValidation;
    @InjectMocks private UpdateInstitutionHandler handler;

    private UpdateInstitutionRequest request() {
        return new UpdateInstitutionRequest("Nome Atualizado", "Rua Nova", 42, null,
                "Centro", "Curitiba", "PR", "80000-000", "(41) 99999-9999");
    }

    @Test
    @DisplayName("UNI_03.01 - Deve atualizar a instituição pelo CNPJ após validar o tenant")
    void shouldUpdateInstitutionWithValidData() {
        Institution institution = new Institution();
        institution.setId(10L);
        institution.setCnpj("12345678000195");
        try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getInstitutionId).thenReturn(10L);
            when(institutionRepository.findByCnpjAndDeletedAtIsNull(institution.getCnpj()))
                    .thenReturn(Optional.of(institution));

            handler.updateinstitution(institution.getCnpj(), request());

            verify(tenantValidation).validateInstitution(10L);
            verify(institutionRepository).save(institution);
            assertEquals("Nome Atualizado", institution.getName());
        }
    }

    @Test
    @DisplayName("UNI_03.02 - Deve rejeitar atualização de instituição inexistente ou excluída")
    void shouldRejectMissingInstitution() {
        try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getInstitutionId).thenReturn(10L);
            when(institutionRepository.findByCnpjAndDeletedAtIsNull("12345678000195"))
                    .thenReturn(Optional.empty());

            NotFoundException exception = assertThrows(NotFoundException.class,
                    () -> handler.updateinstitution("12345678000195", request()));

            assertEquals(InstitutionMessages.INSTITUTION_NOT_FOUND, exception.getMessage());
            verify(institutionRepository, never()).save(any());
        }
    }

    @Test
    @DisplayName("UNI_03.03 - Deve atualizar dados sem substituir imagens não enviadas")
    void shouldUpdateCurrentInstitutionWithoutReplacingUnsentImages() throws IOException {
        Institution institution = new Institution();
        institution.setId(10L);
        institution.setLogoKey("logo-anterior.png");
        institution.setSignatureKey("assinatura-anterior.png");
        try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getInstitutionId).thenReturn(10L);
            when(institutionRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(institution));

            handler.updateCurrentInstitution(request(), null, null);

            verify(institutionRepository).save(institution);
            verifyNoInteractions(uploadImage, s3Client);
            assertAll(
                    () -> assertEquals("logo-anterior.png", institution.getLogoKey()),
                    () -> assertEquals("assinatura-anterior.png", institution.getSignatureKey())
            );
        }
    }

    @Test
    @DisplayName("UNI_03.04 - Deve substituir as imagens após upload bem-sucedido")
    void shouldReplaceImagesAfterSuccessfulUpload() throws IOException {
        Institution institution = new Institution();
        institution.setId(10L);
        MultipartFile logo = new MockMultipartFile("logo", "logo.png", "image/png", new byte[]{1});
        MultipartFile signature = new MockMultipartFile("signature", "signature.png", "image/png", new byte[]{2});
        try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getInstitutionId).thenReturn(10L);
            when(institutionRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(institution));
            when(uploadImage.uploadImageToRF2(logo)).thenReturn("logo-novo.png");
            when(uploadImage.uploadImageToRF2(signature)).thenReturn("assinatura-nova.png");

            handler.updateCurrentInstitution(request(), logo, signature);

            assertAll(
                    () -> assertEquals("logo-novo.png", institution.getLogoKey()),
                    () -> assertEquals("assinatura-nova.png", institution.getSignatureKey())
            );
            verify(uploadImage).uploadImageToRF2(logo);
            verify(uploadImage).uploadImageToRF2(signature);
            verify(institutionRepository).save(institution);
        }
    }

    @Test
    @DisplayName("UNI_03.05 - Não deve persistir dados quando o upload de imagem falha")
    void shouldNotSaveInstitutionWhenUploadFails() throws IOException {
        Institution institution = new Institution();
        institution.setId(10L);
        MultipartFile logo = new MockMultipartFile("logo", "logo.png", "image/png", new byte[]{1});
        try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getInstitutionId).thenReturn(10L);
            when(institutionRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(institution));
            when(uploadImage.uploadImageToRF2(logo)).thenThrow(new IOException("storage unavailable"));

            assertThrows(IOException.class, () -> handler.updateCurrentInstitution(request(), logo, null));

            verify(institutionRepository, never()).save(any());
        }
    }
    @Test
    @DisplayName("UNI_03.06 - Deve rejeitar atualização de instituição de outro tenant")
    void shouldRejectUpdateOutsideAuthenticatedTenant() {
        Institution otherTenantInstitution = new Institution();
        otherTenantInstitution.setId(11L);
        try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getInstitutionId).thenReturn(10L);
            when(institutionRepository.findByCnpjAndDeletedAtIsNull("12345678000195"))
                    .thenReturn(Optional.of(otherTenantInstitution));

            NotFoundException exception = assertThrows(NotFoundException.class,
                    () -> handler.updateinstitution("12345678000195", request()));

            assertEquals(InstitutionMessages.INSTITUTION_NOT_FOUND, exception.getMessage());
            verify(institutionRepository, never()).save(any());
        }
    }

    @Test
    @DisplayName("UNI_03.07 - Deve interromper a atualização quando o tenant é inválido")
    void shouldRejectUpdateWhenTenantValidationFails() {
        try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getInstitutionId).thenReturn(10L);
            doThrow(new NotFoundException(InstitutionMessages.INSTITUTION_NOT_FOUND))
                    .when(tenantValidation).validateInstitution(10L);

            assertThrows(NotFoundException.class,
                    () -> handler.updateinstitution("12345678000195", request()));

            verifyNoInteractions(institutionRepository);
        }
    }

    @Test
    @DisplayName("UNI_03.08 - Não deve remover a imagem antiga quando o novo upload falha")
    void shouldNotDeleteOldImageWhenReplacementUploadFails() throws IOException {
        Institution institution = new Institution();
        institution.setId(10L);
        institution.setLogoKey("logo-anterior.png");
        MultipartFile logo = new MockMultipartFile("logo", "logo.png", "image/png", new byte[]{1});
        try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getInstitutionId).thenReturn(10L);
            when(institutionRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(institution));
            when(uploadImage.uploadImageToRF2(logo)).thenThrow(new IOException("storage unavailable"));

            assertThrows(IOException.class, () -> handler.updateCurrentInstitution(request(), logo, null));

            verify(institutionRepository, never()).save(any());
            verifyNoInteractions(s3Client);
        }
    }}