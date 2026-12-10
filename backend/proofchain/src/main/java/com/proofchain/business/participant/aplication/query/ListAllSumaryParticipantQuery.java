package com.proofchain.business.participant.aplication.query;

import com.proofchain.admin.institution.domain.model.Institution;
import com.proofchain.admin.institution.infrastructure.repository.InstitutionRepository;
import com.proofchain.business.participant.domain.model.Participant;
import com.proofchain.business.participant.infrastructure.repository.ParticipantRepository;
import com.proofchain.business.participant.interfaces.dto.response.ParticipantOptionResponse;
import com.proofchain.business.participant.interfaces.dto.response.ParticipantSumaryResponse;
import com.proofchain.shared.exception.NotFoundException;
import com.proofchain.shared.exception.messages.InstitutionMessages;
import com.proofchain.shared.exception.messages.ParticipantMessages;
import com.proofchain.shared.security.SecurityUtils;
import com.proofchain.shared.util.TenantValidation;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class ListAllSumaryParticipantQuery {

    private final ParticipantRepository participantRepository;
    private final InstitutionRepository institutionRepository;
    private final TenantValidation tenantValidation;

    public Page<ParticipantSumaryResponse> listAll(){
        /*
         * =========================================================
         * CONTEXTO DE INSTITUIÇÃO (TENANT)
         * =========================================================
         */

        Long institutionId = SecurityUtils.getInstitutionId();
        tenantValidation.validateInstitution(institutionId);
        Institution institution = institutionRepository.findByIdAndDeletedAtIsNull(institutionId)
                .orElseThrow(() -> new NotFoundException(InstitutionMessages.INSTITUTION_NOT_FOUND));

        /*
         * =========================================================
         * CARREGAR DADOS DE PARTICIPANT
         * =========================================================
         */

        Pageable pageable = PageRequest.of(
                0,               // página
                10,                         // registros por página
                Sort.by("name").ascending() // ordenação
        );
        Page<ParticipantSumaryResponse> participantSumaryResponse = participantRepository.listParticipantSumary(institutionId, pageable);
        return participantSumaryResponse;
    }

    public List<ParticipantOptionResponse> listActive() {
        Long institutionId = SecurityUtils.getInstitutionId();
        tenantValidation.validateInstitution(institutionId);

        institutionRepository.findByIdAndDeletedAtIsNull(institutionId)
                .orElseThrow(() -> new NotFoundException(InstitutionMessages.INSTITUTION_NOT_FOUND));

        List<ParticipantOptionResponse> listParticipant = participantRepository.listActiveParticipantsByInstitution(institutionId);
        if (listParticipant.isEmpty()) {
            throw new NotFoundException(ParticipantMessages.PARTICIPANT_NOT_FOUND);
        }
        System.out.println("\n\n\n" + listParticipant + "\n\n\n");
        return listParticipant;
    }
}


