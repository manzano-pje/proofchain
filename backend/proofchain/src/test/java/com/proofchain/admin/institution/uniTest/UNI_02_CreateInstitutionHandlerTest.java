package com.proofchain.admin.institution.uniTest;

import com.proofchain.admin.institution.application.handler.CreateInstitutionHandler;
import com.proofchain.admin.institution.domain.model.Institution;
import com.proofchain.admin.institution.infrastructure.repository.InstitutionRepository;
import com.proofchain.admin.institution.interfaces.dtos.request.CreateInstitutionRequestDto;
import com.proofchain.admin.plan.domain.model.Plans;
import com.proofchain.admin.plan.infrastructure.repository.PlansRepository;
import com.proofchain.admin.subscription.domain.model.Subscriptions;
import com.proofchain.admin.subscription.infrastructure.repository.SubscriptionRepository;
import com.proofchain.shared.exception.AlreadyExistsException;
import com.proofchain.shared.exception.BusinessException;
import com.proofchain.shared.exception.NotFoundException;
import com.proofchain.shared.exception.messages.InstitutionMessages;
import com.proofchain.shared.exception.messages.PlanMessages;
import com.proofchain.user.domain.exception.UserRegisteredException;
import com.proofchain.user.domain.model.User;
import com.proofchain.user.domain.model.UserRole;
import com.proofchain.user.infrastructure.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UNI_02_CreateInstitutionHandlerTest {

    @Mock private InstitutionRepository institutionRepository;
    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private SubscriptionRepository subscriptionRepository;
    @Mock private PlansRepository plansRepository;
    @InjectMocks private CreateInstitutionHandler handler;

    private CreateInstitutionRequestDto request(String cnpj, String name, String email, Long planId) {
        CreateInstitutionRequestDto dto = new CreateInstitutionRequestDto();
        dto.setCnpj(cnpj);
        dto.setName(name);
        dto.setEmail(email);
        dto.setPassword("senha-segura");
        dto.setUserName("Admin Teste");
        dto.setIdPlan(planId);
        return dto;
    }

    @Test
    @DisplayName("UNI_02.01 - Deve criar instituição, usuário administrador e assinatura")
    void shouldCreateInstitutionAdminUserAndSubscriptionForValidRequest() {
        CreateInstitutionRequestDto request = request("12345678000195", "Instituicao Teste", "admin@example.com", 1L);
        when(institutionRepository.findByCnpj(request.getCnpj())).thenReturn(Optional.empty());
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode("senha-segura")).thenReturn("senha-codificada");
        when(plansRepository.findById(1L)).thenReturn(Optional.of(new Plans()));

        handler.createinstitution(request);

        ArgumentCaptor<Institution> institutionCaptor = ArgumentCaptor.forClass(Institution.class);
        ArgumentCaptor<Subscriptions> subscriptionCaptor = ArgumentCaptor.forClass(Subscriptions.class);
        verify(institutionRepository).save(institutionCaptor.capture());
        verify(subscriptionRepository).save(subscriptionCaptor.capture());
        Institution savedInstitution = institutionCaptor.getValue();
        User savedAdmin = savedInstitution.getListUsers().get(0);
        assertAll(
                () -> assertEquals(request.getCnpj(), savedInstitution.getCnpj()),
                () -> assertEquals(request.getName(), savedInstitution.getName()),
                () -> assertEquals(request.getEmail(), savedInstitution.getEmail()),
                () -> assertTrue(savedInstitution.getActive()),
                () -> assertEquals("senha-codificada", savedAdmin.getPassword()),
                () -> assertEquals(UserRole.ADMIN, savedAdmin.getRole()),
                () -> assertSame(savedInstitution, savedAdmin.getInstitution()),
                () -> assertSame(savedInstitution, subscriptionCaptor.getValue().getInstitution())
        );
        verify(passwordEncoder).encode("senha-segura");
    }

    @Test
    @DisplayName("UNI_02.02 - Deve atribuir papel de super administrador para o CNPJ configurado")
    void shouldAssignSuperAdminRoleForConfiguredCnpj() {
        CreateInstitutionRequestDto request = request("43419597000116", "Instituicao Teste", "admin@example.com", 1L);
        when(institutionRepository.findByCnpj(request.getCnpj())).thenReturn(Optional.empty());
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("encoded");
        when(plansRepository.findById(1L)).thenReturn(Optional.of(new Plans()));

        handler.createinstitution(request);

        ArgumentCaptor<Institution> captor = ArgumentCaptor.forClass(Institution.class);
        verify(institutionRepository).save(captor.capture());
        assertEquals(UserRole.SUPER_ADMIN, captor.getValue().getListUsers().get(0).getRole());
    }

    @Test
    @DisplayName("UNI_02.03 - Deve rejeitar CNPJ nulo ou com tamanho diferente de 14")
    void shouldRejectMissingOrWrongLengthCnpj() {
        assertAll(
                () -> assertThrows(BusinessException.class,
                        () -> handler.createinstitution(request(null, "Instituicao Teste", "admin@example.com", 1L))),
                () -> assertThrows(BusinessException.class,
                        () -> handler.createinstitution(request("1234", "Instituicao Teste", "admin@example.com", 1L)))
        );
        verifyNoInteractions(institutionRepository, userRepository, passwordEncoder, subscriptionRepository, plansRepository);
    }

    @Test
    @DisplayName("UNI_02.04 - Deve rejeitar nome ausente ou menor que cinco caracteres")
    void shouldRejectMissingOrTooShortName() {
        assertAll(
                () -> assertThrows(BusinessException.class,
                        () -> handler.createinstitution(request("12345678000195", null, "admin@example.com", 1L))),
                () -> assertThrows(BusinessException.class,
                        () -> handler.createinstitution(request("12345678000195", "Test", "admin@example.com", 1L)))
        );
        verifyNoInteractions(institutionRepository, userRepository, passwordEncoder, subscriptionRepository, plansRepository);
    }

    @Test
    @DisplayName("UNI_02.05 - Deve rejeitar e-mail ausente")
    void shouldRejectMissingEmail() {
        assertThrows(BusinessException.class,
                () -> handler.createinstitution(request("12345678000195", "Instituicao Teste", null, 1L)));
        verifyNoInteractions(institutionRepository, userRepository, passwordEncoder, subscriptionRepository, plansRepository);
    }

    @Test
    @DisplayName("UNI_02.06 - Deve rejeitar CNPJ já cadastrado em instituição ativa")
    void shouldRejectDuplicateActiveCnpj() {
        CreateInstitutionRequestDto request = request("12345678000195", "Instituicao Teste", "admin@example.com", 1L);
        Institution existing = new Institution();
        existing.setDeletedAt(null);
        when(institutionRepository.findByCnpj(request.getCnpj())).thenReturn(Optional.of(existing));

        AlreadyExistsException exception = assertThrows(AlreadyExistsException.class,
                () -> handler.createinstitution(request));

        assertEquals(InstitutionMessages.INSTITUTION_ALREADY_EXISTS, exception.getMessage());
        verify(institutionRepository, never()).save(any());
        verifyNoInteractions(userRepository, passwordEncoder, subscriptionRepository, plansRepository);
    }

    @Test
    @DisplayName("UNI_02.07 - Deve rejeitar e-mail já usado por outro usuário")
    void shouldRejectEmailAlreadyUsed() {
        CreateInstitutionRequestDto request = request("12345678000195", "Instituicao Teste", "admin@example.com", 1L);
        when(institutionRepository.findByCnpj(request.getCnpj())).thenReturn(Optional.empty());
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThrows(UserRegisteredException.class, () -> handler.createinstitution(request));
        verify(institutionRepository, never()).save(any());
        verify(passwordEncoder, never()).encode(any());
        verifyNoInteractions(subscriptionRepository, plansRepository);
    }

    @Test
    @DisplayName("UNI_02.08 - Deve rejeitar cadastro quando o plano não existe")
    void shouldRejectWhenPlanDoesNotExist() {
        CreateInstitutionRequestDto request = request("12345678000195", "Instituicao Teste", "admin@example.com", 1L);
        when(institutionRepository.findByCnpj(request.getCnpj())).thenReturn(Optional.empty());
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("encoded");
        when(plansRepository.findById(1L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> handler.createinstitution(request));

        assertEquals(PlanMessages.PLAN_NOT_FOUND, exception.getMessage());
        verify(institutionRepository, never()).save(any());
        verify(subscriptionRepository, never()).save(any());
    }

    @Test
    @DisplayName("UNI_02.09 - Deve reativar instituição excluída logicamente")
    void shouldReactivatePreviouslyDeletedInstitution() {
        CreateInstitutionRequestDto request = request("12345678000195", "Instituicao Teste", "admin@example.com", 1L);
        Institution deleted = new Institution();
        deleted.setDeletedAt(Instant.now());
        deleted.setActive(false);
        when(institutionRepository.findByCnpj(request.getCnpj())).thenReturn(Optional.of(deleted));

        handler.createinstitution(request);

        assertNull(deleted.getDeletedAt());
        assertTrue(deleted.getActive());
        verify(institutionRepository).save(deleted);
        verifyNoInteractions(userRepository, passwordEncoder, subscriptionRepository, plansRepository);
    }
}