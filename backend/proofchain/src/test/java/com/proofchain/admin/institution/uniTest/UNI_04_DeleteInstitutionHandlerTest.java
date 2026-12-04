package com.proofchain.admin.institution.uniTest;

import com.proofchain.admin.institution.application.handler.DeleteInstitutionHandler;
import com.proofchain.admin.institution.domain.model.Institution;
import com.proofchain.admin.institution.infrastructure.repository.InstitutionRepository;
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

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UNI_04_DeleteInstitutionHandlerTest {

    @Mock private InstitutionRepository institutionRepository;
    @Mock private TenantValidation tenantValidation;
    @InjectMocks private DeleteInstitutionHandler handler;

    @Test
    @DisplayName("UNI_04.01 - Deve marcar instituição como excluída e inativa")
    void shouldSetDeletedAtAndDeactivateInstitution() {
        Institution institution = new Institution();
        institution.setActive(true);
        try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getInstitutionId).thenReturn(10L);
            when(institutionRepository.findByCnpjAndDeletedAtIsNull("12345678000195"))
                    .thenReturn(Optional.of(institution));

            handler.deleteinstitution("12345678000195");

            assertAll(
                    () -> assertFalse(institution.getActive()),
                    () -> assertNotNull(institution.getDeletedAt()),
                    () -> assertFalse(institution.getDeletedAt().isAfter(Instant.now()))
            );
            verify(tenantValidation).validateInstitution(10L);
        }
    }

    @Test
    @DisplayName("UNI_04.02 - Deve rejeitar exclusão de instituição inexistente ou já excluída")
    void shouldRejectInstitutionNotFound() {
        try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getInstitutionId).thenReturn(10L);
            when(institutionRepository.findByCnpjAndDeletedAtIsNull("12345678000195"))
                    .thenReturn(Optional.empty());

            NotFoundException exception = assertThrows(NotFoundException.class,
                    () -> handler.deleteinstitution("12345678000195"));

            assertEquals(InstitutionMessages.INSTITUTION_NOT_FOUND, exception.getMessage());
        }
    }

    @Test
    @DisplayName("UNI_04.03 - Deve validar o tenant antes de buscar a instituição")
    void shouldValidateTenantBeforeLoadingInstitution() {
        try (MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class)) {
            security.when(SecurityUtils::getInstitutionId).thenReturn(10L);
            doThrow(new NotFoundException(InstitutionMessages.INSTITUTION_NOT_FOUND))
                    .when(tenantValidation).validateInstitution(10L);

            assertThrows(NotFoundException.class,
                    () -> handler.deleteinstitution("12345678000195"));

            verifyNoInteractions(institutionRepository);
        }
    }
}