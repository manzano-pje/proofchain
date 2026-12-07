package com.proofchain.business.courseClass.application.handler;

import com.proofchain.business.courseClass.infrastructure.repository.CourseClassRepository;
import com.proofchain.business.courseClass.interfaces.dto.response.CourseClassReturn;
import com.proofchain.business.courseClass.interfaces.dto.response.ListCourseClassReturn;
import com.proofchain.shared.exception.NotFoundException;
import com.proofchain.shared.exception.messages.CourseMessages;
import com.proofchain.shared.security.SecurityUtils;
import com.proofchain.shared.util.TenantValidation;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class ListOneCourseClassQuery {

    private final CourseClassRepository courseClassRepository;
    private final TenantValidation tenantValidation;

    @Transactional
    public CourseClassReturn listOneCourclass(Long id){

        /*
         * =========================================================
         * CONTEXTO DE INSTITUIÇÃO (TENANT)
         * =========================================================
         */

        Long institutionId = SecurityUtils.getInstitutionId();
        tenantValidation.validateInstitution(institutionId);

        /*
         * =========================================================
         * VALIDAÇÃO DE REGRA DE NEGÓCIO
         * =========================================================
         */

        var courseClassOptional = courseClassRepository.findByIdAndInstitution(id, institutionId);
        if(courseClassOptional.isEmpty()){
            throw new NotFoundException(CourseMessages.COURSE_NOT_FOUND);
        }

        return  new CourseClassReturn(courseClassOptional.get());
    }
}
