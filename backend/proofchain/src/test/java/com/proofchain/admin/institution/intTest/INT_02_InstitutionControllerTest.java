package com.proofchain.admin.institution.intTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.proofchain.admin.institution.application.handler.CreateInstitutionHandler;
import com.proofchain.admin.institution.application.handler.DeleteInstitutionHandler;
import com.proofchain.admin.institution.application.handler.UpdateInstitutionHandler;
import com.proofchain.admin.institution.application.query.ListAllInstitutionHandler;
import com.proofchain.admin.institution.application.query.ListOneInstitutionHandler;
import com.proofchain.admin.institution.interfaces.controller.InstitutionController;
import com.proofchain.admin.institution.interfaces.dtos.response.InstitutionResponse;
import jakarta.validation.Validator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes da camada MVC para rotas, serialização, validação do request e delegação.
 * O teste usa MockMvc standalone; autorização do Spring Security requer teste de
 * integração com a cadeia de segurança da aplicação.
 */
class INT_02_InstitutionControllerTest {

    private CreateInstitutionHandler createInstitution;
    private DeleteInstitutionHandler deleteInstitution;
    private ListAllInstitutionHandler listAllInstitution;
    private ListOneInstitutionHandler listOneInstitution;
    private UpdateInstitutionHandler updateInstitution;
    private LocalValidatorFactoryBean validatorFactory;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        createInstitution = mock(CreateInstitutionHandler.class);
        deleteInstitution = mock(DeleteInstitutionHandler.class);
        listAllInstitution = mock(ListAllInstitutionHandler.class);
        listOneInstitution = mock(ListOneInstitutionHandler.class);
        updateInstitution = mock(UpdateInstitutionHandler.class);
        validatorFactory = new LocalValidatorFactoryBean();
        validatorFactory.afterPropertiesSet();
        Validator validator = validatorFactory.getValidator();
        InstitutionController controller = new InstitutionController(
                createInstitution,
                deleteInstitution,
                listAllInstitution,
                listOneInstitution,
                updateInstitution);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setValidator(validatorFactory)
                .build();
    }

    @AfterEach
    void closeValidator() {
        validatorFactory.destroy();
    }

    @Test
    @DisplayName("INT_02.01 - Deve cadastrar instituição e responder 201")
    void shouldRegisterInstitutionAndReturnCreated() throws Exception {
        String body = """
                {"name":"Instituicao Teste","cnpj":"12345678000195","userName":"Admin Teste","email":"admin@example.com","password":"senha-segura","idPlan":1}
                """;

        mockMvc.perform(post("/api/v1/institution/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(content().string("Instituição cadastrada com sucesso."));

        verify(createInstitution).createinstitution(any());
    }

    @Test
    @DisplayName("INT_02.02 - Deve retornar erro de parsing para JSON malformado")
    void shouldRejectMalformedRegistrationJson() throws Exception {
        mockMvc.perform(post("/api/v1/institution/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(createInstitution);
    }

    @Test
    @DisplayName("INT_02.03 - Deve rejeitar cadastro com CNPJ inválido")
    void shouldRejectInvalidRegistrationPayload() throws Exception {
        String body = """
                {"name":"Instituicao Teste","cnpj":"12345678000199","userName":"Admin Teste","email":"admin@example.com","password":"senha-segura","idPlan":1}
                """;

        mockMvc.perform(post("/api/v1/institution/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(createInstitution);
    }

    @Test
    @DisplayName("INT_02.04 - Deve atualizar instituição e responder 200")
    void shouldUpdateInstitutionAndReturnOk() throws Exception {
        String body = """
                {"name":"Nome Atualizado","address":"Rua Nova","number":42,"complement":null,"neighborhood":"Centro","city":"Curitiba","state":"PR","postalCode":"80000-000","phone":"(41) 99999-9999"}
                """;

        mockMvc.perform(patch("/api/v1/institution/update/{cnpj}", "12345678000195")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().string("Instituição atualizada com sucesso."));

        verify(updateInstitution).updateinstitution(eq("12345678000195"), any());
    }

    @Test
    @DisplayName("INT_02.05 - Deve rejeitar atualização com estado de tamanho inválido")
    void shouldRejectInvalidUpdateRequest() throws Exception {
        String body = """
                {"name":"Nome Atualizado","state":"P","postalCode":"80000-000","phone":"(41) 99999-9999"}
                """;

        mockMvc.perform(patch("/api/v1/institution/update/{cnpj}", "12345678000195")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(updateInstitution);
    }

    @Test
    @DisplayName("INT_02.06 - Deve consultar a instituição atual e serializar o DTO")
    void shouldReturnCurrentInstitution() throws Exception {
        when(listOneInstitution.getCurrentInstitution()).thenReturn(
                new InstitutionResponse(10L, "Instituicao Teste", "12345678000195", "admin@example.com",
                        null, null, null, null, null, null, null, null, null, null, true, null, null));

        mockMvc.perform(get("/api/v1/institution/get"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("Instituicao Teste"));
    }

    @Test
    @DisplayName("INT_02.07 - Deve listar instituições retornadas pelo handler")
    void shouldListInstitutions() throws Exception {
        when(listAllInstitution.getAllinstitution()).thenReturn(List.of(
                new InstitutionResponse(10L, "Instituicao Teste", "12345678000195", "admin@example.com",
                        null, null, null, null, null, null, null, null, null, null, true, null, null)));

        mockMvc.perform(get("/api/v1/institution/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].name").value("Instituicao Teste"));
    }

    @Test
    @DisplayName("INT_02.08 - Deve consultar instituição pelo CNPJ")
    void shouldGetInstitutionByCnpj() throws Exception {
        when(listOneInstitution.getOneinstitution("12345678000195")).thenReturn(
                new InstitutionResponse(10L, "Instituicao Teste", "12345678000195", "admin@example.com",
                        null, null, null, null, null, null, null, null, null, null, true, null, null));

        mockMvc.perform(get("/api/v1/institution/get/{cnpj}", "12345678000195"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cnpj").value("12345678000195"));
    }

    @Test
    @DisplayName("INT_02.09 - Deve excluir instituição e responder 200")
    void shouldDeleteInstitution() throws Exception {
        mockMvc.perform(delete("/api/v1/institution/delete/{cnpj}", "12345678000195"))
                .andExpect(status().isOk())
                .andExpect(content().string("Instituição apagada com sucesso."));

        verify(deleteInstitution).deleteinstitution("12345678000195");
    }
}