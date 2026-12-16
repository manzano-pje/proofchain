package com.proofchain.business.courseClass.application.Query;

import com.proofchain.admin.institution.infrastructure.repository.InstitutionRepository;
import com.proofchain.business.courseClass.infrastructure.repository.CourseClassRepository;
import com.proofchain.shared.security.SecurityUtils;
import com.proofchain.shared.util.TenantValidation;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class LengthCourseClassQuery {

    private final CourseClassRepository courseClassRepository;
    private final InstitutionRepository institutionRepository;
    private final TenantValidation tenantValidation;

    public Long lengthCourseClass(){
        Long institutionId = SecurityUtils.getInstitutionId();
        tenantValidation.validateInstitution(institutionId);

        return courseClassRepository.lengthCourseClass(institutionId);

    }
}
