package com.proofchain.business.courseClass.application.handler;

import com.proofchain.business.courseClass.domain.model.CourseClass;
import com.proofchain.business.courseClass.infrastructure.repository.CourseClassRepository;
import com.proofchain.business.participant.domain.model.Participant;
import com.proofchain.business.participant.infrastructure.repository.ParticipantRepository;
import com.proofchain.shared.exception.AlreadyExistsException;
import com.proofchain.shared.exception.BusinessException;
import com.proofchain.shared.exception.NotFoundException;
import com.proofchain.shared.exception.messages.CouseClassMessages;
import com.proofchain.shared.exception.messages.ParticipantMessages;
import com.proofchain.shared.security.SecurityUtils;
import com.proofchain.shared.util.TenantValidation;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
@AllArgsConstructor
public class AddParticipantToCourseClassHandler {

    private final CourseClassRepository courseClassRepository;
    private final ParticipantRepository participantRepository;
    private final TenantValidation tenantValidation;

    // TODO: inserir campo startIn

    @Transactional
    public void addParticipant(Long courseClassId, Long participantId) {
        Long institutionId = SecurityUtils.getInstitutionId();
        tenantValidation.validateInstitution(institutionId);

        CourseClass courseClass = courseClassRepository
                .findByIdAndInstitution(courseClassId, institutionId)
                .orElseThrow(() -> new NotFoundException(CouseClassMessages.COURSECLASS_NOT_FOUND));

        if (!courseClass.isActive()) {
            throw new BusinessException(CouseClassMessages.COURSECLASS_INACTIVE);
        }

        Participant participant = participantRepository
                .findActiveByIdAndInstitution(participantId, institutionId)
                .orElseThrow(() -> new NotFoundException(ParticipantMessages.PARTICIPANT_NOT_FOUND));

        if (courseClass.getParticipants() == null) {
            courseClass.setParticipants(new ArrayList<>());
        }

        boolean alreadyEnrolled = courseClass.getParticipants() != null
                                  && courseClass.getParticipants().stream()
                .anyMatch(existing -> existing.getId().equals(participantId));
        if (alreadyEnrolled) {
            throw new AlreadyExistsException(CouseClassMessages.PARTICIPANT_ALREADY_ENROLLED);
        }

        courseClass.getParticipants().add(participant);
        courseClassRepository.save(courseClass);
    }
}
