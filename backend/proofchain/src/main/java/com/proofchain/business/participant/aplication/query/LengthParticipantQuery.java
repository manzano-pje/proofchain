package com.proofchain.business.participant.aplication.query;

import com.proofchain.admin.institution.infrastructure.repository.InstitutionRepository;
import com.proofchain.business.participant.infrastructure.repository.ParticipantRepository;
import com.proofchain.shared.security.SecurityUtils;
import com.proofchain.shared.util.TenantValidation;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class LengthParticipantQuery {

    private final ParticipantRepository participantRepository;
    private final TenantValidation tenantValidation;
    private final InstitutionRepository institutionRepository;

    public Long lengthParticipantQuery(){

        Long institutionId = SecurityUtils.getInstitutionId();
        tenantValidation.validateInstitution(institutionId);
        return participantRepository.lengthParticipant(institutionId);
    }
}
