package com.proofchain.admin.institution.intTest;

import com.proofchain.admin.institution.domain.model.Institution;
import com.proofchain.admin.institution.infrastructure.repository.InstitutionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:proofchain-institution;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
class INT_01_InstitutionRepositoryTest {

    @Autowired private InstitutionRepository institutionRepository;

    @Test
    @DisplayName("INT_01.01 - Deve localizar instituição por CNPJ somente quando não excluída")
    void shouldFindInstitutionByCnpjWhenNotDeleted() {
        Institution active = saveInstitution("Ativa", "12345678000195", null);
        saveInstitution("Excluida", "11222333000181", Instant.now());

        assertEquals(active.getId(), institutionRepository
                .findByCnpjAndDeletedAtIsNull("12345678000195").orElseThrow().getId());
        assertTrue(institutionRepository.findByCnpjAndDeletedAtIsNull("11222333000181").isEmpty());
    }

    @Test
    @DisplayName("INT_01.02 - Deve localizar instituição por identificador somente quando não excluída")
    void shouldFindInstitutionByIdWhenNotDeleted() {
        Institution active = saveInstitution("Ativa", "12345678000195", null);
        Institution deleted = saveInstitution("Excluida", "11222333000181", Instant.now());

        assertTrue(institutionRepository.findByIdAndDeletedAtIsNull(active.getId()).isPresent());
        assertTrue(institutionRepository.findByIdAndDeletedAtIsNull(deleted.getId()).isEmpty());
    }

    @Test
    @DisplayName("INT_01.03 - Deve listar e verificar somente instituições não excluídas")
    void shouldListAndCheckOnlyNonDeletedInstitutions() {
        Institution active = saveInstitution("Ativa", "12345678000195", null);
        Institution deleted = saveInstitution("Excluida", "11222333000181", Instant.now());

        assertEquals(1, institutionRepository.findAllByDeletedAtIsNull().size());
        assertTrue(institutionRepository.existsByIdAndDeletedAtIsNull(active.getId()));
        assertFalse(institutionRepository.existsByIdAndDeletedAtIsNull(deleted.getId()));
    }

    @Test
    @DisplayName("INT_01.04 - Deve localizar CNPJ incluindo instituição excluída quando solicitado")
    void shouldFindInstitutionByCnpjIncludingDeletedWhenRequested() {
        Institution deleted = saveInstitution("Excluida", "11222333000181", Instant.now());

        assertEquals(deleted.getId(), institutionRepository.findByCnpj("11222333000181")
                .orElseThrow().getId());
    }

    private Institution saveInstitution(String name, String cnpj, Instant deletedAt) {
        Institution institution = new Institution();
        institution.setName(name);
        institution.setCnpj(cnpj);
        institution.setEmail(name.toLowerCase() + "@example.com");
        institution.setActive(deletedAt == null);
        institution.setDeletedAt(deletedAt);
        return institutionRepository.saveAndFlush(institution);
    }
}