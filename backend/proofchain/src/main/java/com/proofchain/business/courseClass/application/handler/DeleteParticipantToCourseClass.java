package com.proofchain.business.courseClass.application.handler;

import com.proofchain.business.courseClass.infrastructure.repository.CourseClassRepository;
import com.proofchain.shared.exception.NotFoundException;
import com.proofchain.shared.exception.messages.CouseClassMessages;
import com.proofchain.shared.security.SecurityUtils;
import com.proofchain.shared.util.TenantValidation;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class DeleteParticipantToCourseClass {

    private final CourseClassRepository courseClassRepository;
    private final TenantValidation tenantValidation;


    // TODO: inserir campo startIn

    @Transactional
    public void deleteParticipant(Long courseId, Long idParticipant){

        Long institutionId = SecurityUtils.getInstitutionId();
        tenantValidation.validateInstitution(institutionId);

        var courseClass = courseClassRepository.findByIdAndInstitution(courseId, institutionId);
        if(courseClass.isEmpty()){
            throw new NotFoundException(CouseClassMessages.COURSECLASS_NOT_FOUND);
        }
        if(!courseClass.get().isActive()){
            throw new NotFoundException(CouseClassMessages.COURSECLASS_INACTIVE);
        }


        boolean alreadyEnrolled = courseClass.get().getParticipants() != null
                && courseClass.get().getParticipants().stream()
                .anyMatch(existing -> existing.getId().equals(idParticipant));
        if (!alreadyEnrolled) {
            throw new NotFoundException(CouseClassMessages.PARTICIPANT_NOT_ENROLLED);
        }

        courseClassRepository.deleteById(idParticipant);
    }
}
