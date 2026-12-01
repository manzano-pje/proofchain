package com.proofchain.admin.institution.uniTest;

import com.proofchain.admin.institution.domain.model.Institution;
import com.proofchain.admin.institution.interfaces.dtos.request.UpdateInstitutionRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UNI_01_InstitutionTest {

    private static Validator validator;
    private static jakarta.validation.ValidatorFactory validatorFactory;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    @DisplayName("UNI_01.01 - Deve aceitar CNPJ válido na entidade")
    void shouldAcceptValidCnpj() {
        Institution institution = new Institution();
        institution.setName("Instituicao valida");
        institution.setCnpj("43419597000116");
        institution.setEmail("contato@example.com");

        assertTrue(validator.validate(institution).isEmpty());
    }

    @Test
    @DisplayName("UNI_01.02 - Deve rejeitar CNPJ inválido na entidade")
    void shouldRejectInvalidCnpj() {
        Institution institution = new Institution();
        institution.setName("Instituicao valida");
        institution.setCnpj("12345678000199");
        institution.setEmail("contato@example.com");

        assertTrue(validator.validate(institution).stream()
                .anyMatch(violation -> "cnpj".equals(violation.getPropertyPath().toString())));
    }

    @Test
    @DisplayName("UNI_01.03 - Deve atualizar os campos presentes na requisição")
    void shouldApplyUpdateFromRequest() {
        Institution institution = new Institution();
        UpdateInstitutionRequest request = new UpdateInstitutionRequest(
                "Nome Atualizado", "Rua Nova", 42, "Sala 3", "Centro",
                "Curitiba", "PR", "80000-000", "(41) 99999-9999");

        institution.updateFrom(request);

        assertAll(
                () -> assertEquals("Nome Atualizado", institution.getName()),
                () -> assertEquals("Rua Nova", institution.getAddress()),
                () -> assertEquals(42, institution.getNumber()),
                () -> assertEquals("Sala 3", institution.getComplement()),
                () -> assertEquals("Centro", institution.getNeighborhood()),
                () -> assertEquals("Curitiba", institution.getCity()),
                () -> assertEquals("PR", institution.getState()),
                () -> assertEquals("80000-000", institution.getPostalCode()),
                () -> assertEquals("(41) 99999-9999", institution.getPhone())
        );
    }

    @Test
    @DisplayName("UNI_01.04 - Deve preservar CNPJ e e-mail não alteráveis pela requisição")
    void shouldPreserveFieldsNotIncludedInUpdate() {
        Institution institution = new Institution();
        institution.setCnpj("43419597000116");
        institution.setEmail("contato@example.com");
        institution.setActive(true);
        UpdateInstitutionRequest request = new UpdateInstitutionRequest(
                "Nome Atualizado", "Rua Nova", 42, null, "Centro",
                "Curitiba", "PR", "80000-000", "(41) 99999-9999");

        institution.updateFrom(request);

        assertAll(
                () -> assertEquals("43419597000116", institution.getCnpj()),
                () -> assertEquals("contato@example.com", institution.getEmail()),
                () -> assertTrue(institution.getActive())
        );
    }
}