package com.proofchain.business.courseClass.interfaces.controller;

import com.proofchain.business.courseClass.application.Query.LengthCourseClassQuery;
import com.proofchain.business.courseClass.application.Query.ListAllCourseClassQuery;
import com.proofchain.business.courseClass.application.Query.ListOneCourseClassQuery;
import com.proofchain.business.courseClass.application.Query.ListRecentCourseClassQuery;
import com.proofchain.business.courseClass.application.command.RequestCourseClassCommand;
import com.proofchain.business.courseClass.application.handler.*;
import com.proofchain.business.courseClass.interfaces.dto.request.AddParticipantToCourseClassRequest;
import com.proofchain.business.courseClass.interfaces.dto.request.RequestCourseClassDto;
import com.proofchain.business.courseClass.interfaces.dto.response.CourseClassReturn;
import com.proofchain.business.courseClass.interfaces.dto.response.ListCourseClassReturn;
import com.proofchain.business.courseClass.interfaces.dto.response.RecentCourseClassReturn;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 *  CourseClass
 *
 * Função no sistema:
 * Responsável por expor endpoints HTTP relacionados ao domínio de turmas.
 * Atua como camada de entrada da aplicação, recebendo requisições externas e delegando
 * toda lógica de negócio para a camada de aplicação (handlers e commands).
 *
 * Estrutura atual:
 * Controller REST baseado em Spring Boot.
 * Expõe operações de consulta, criação de turmas e matrícula de participantes,
 * com suporte a segurança baseada em roles.
 * Integra-se com camada de aplicação através de Commands e Handlers.
 *
 * Fluxo:
 * 1. Recebe requisição HTTP do cliente
 * 2. Valida entrada via Bean Validation (@Valid)
 * 3. Converte DTO em Command (quando necessário)
 * 4. Encaminha para Handler correspondente
 * 5. Retorna resposta HTTP ao cliente
 *
 * Integração no sistema:
 * Ponto de entrada do módulo de turmas dentro da arquitetura ProofChain.
 */

 @RestController
@AllArgsConstructor

@RequestMapping("/api/v1/courseClass")
public class CourseClassController {

    /*
     * =========================================================
     * DEPENDÊNCIAS (APPLICATION LAYER)
     * =========================================================
     */
    private final CreateCourseClassHandler create;
    private final ListAllCourseClassQuery listAll;
    private final ListOneCourseClassQuery listOne;
//    private final UpdateCourseClassHandler update;
//    private final DeleteCourseClassHandler delete;
    private final AddParticipantToCourseClassHandler addParticipant;
    private final DeleteParticipantToCourseClass deleteParticipant;
    private final LengthCourseClassQuery lengthCourseClass;
    private final ListRecentCourseClassQuery listRecentClasses;

    /*
     * =========================================================
     * ENDPOINT: CREATE COURSECLASS
     * =========================================================
     */
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN', 'USER')")
    @PostMapping("/register")
    public ResponseEntity<Void> createCourseClass(@Valid @RequestBody RequestCourseClassDto dto){
        RequestCourseClassCommand command = new RequestCourseClassCommand(dto);
        create.create(command);
        return ResponseEntity.ok().build();
    }

    /*
     * =========================================================
     * ENDPOINT: LISTALL COURSECLASS
     * =========================================================
     */
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN', 'USER')")
    @GetMapping("/list")
    public List<ListCourseClassReturn> listAllcourseClass(){
        return listAll.listAllcourseClass();
    }

    /*
     * =========================================================
     * ENDPOINT: LIST ONE COURSECLASS
     * =========================================================
     */
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN', 'USER')")
    @GetMapping("/list/courseClasss/{id}")
    public CourseClassReturn listOneCourclass(@Valid @PathVariable  Long id){

        return listOne.listOneCourclass(id);
    }

    /*
     * =========================================================
     * ENDPOINT: LIST 4 RECENT COURSECLASS
     * =========================================================
     */
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN', 'USER')")
    @GetMapping("/recentClasses")
    public List<RecentCourseClassReturn> recentClasses(){
        return listRecentClasses.recentClasses();
    }

    /*
     * =========================================================
     * ENDPOINT: LENGTH COURSECLASS
     * =========================================================
     */
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN', 'USER')")
    @GetMapping("/length")
    public ResponseEntity<Long> lengthCourseClass(){
        Long response = lengthCourseClass.LengthCourseClassQuery();
        return ResponseEntity.ok(response);
    }



    /*
     * =========================================================
     * ENDPOINT: UPDATE COURSECLASS
     * =========================================================
     */

//    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN', 'USER')")
//    @GetMapping("/update/courseClasss")
//    public ResponseEntity<String> UpdateOneCourclass(@Valid @RequestBody  ){
//        return listOne.listOneCourclass(id);
//    }


    /*
     * =========================================================
     * ENDPOINT: INSERT PARTICIPANT IN COURSECLASS
     * =========================================================
     */

    /** Matricula um participante ativo na turma indicada, dentro da instituição autenticada. */
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN', 'USER')")
    @PostMapping("/{courseClassId}/participants")
    public ResponseEntity<Void> addParticipant(
            @PathVariable Long courseClassId,
            @Valid @RequestBody AddParticipantToCourseClassRequest participant
    ){
        addParticipant.addParticipant(courseClassId, participant.participantId());
        return ResponseEntity.noContent().build();
    }

    /*
     * =========================================================
     * ENDPOINT: DELETE PARTICIPANT IN COURSECLASS
     * =========================================================
     */

    /** Matricula um participante ativo na turma indicada, dentro da instituição autenticada. */
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN', 'USER')")
    @DeleteMapping("/{courseClassId}/participants/{participantId}")
    public ResponseEntity<Void> deleteParticipant(
            @PathVariable Long courseClassId,
            @PathVariable Long participantId
    ){
        deleteParticipant.deleteParticipant(courseClassId, participantId);
        return ResponseEntity.ok().build();
    }

}
