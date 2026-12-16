package com.proofchain.business.course.application.query;

import com.proofchain.admin.institution.infrastructure.repository.InstitutionRepository;
import com.proofchain.business.course.infrastructure.repository.CourseRepository;
import com.proofchain.shared.security.SecurityUtils;
import com.proofchain.shared.util.TenantValidation;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class LengthCoursesQuery {

    private final CourseRepository courseRepository;
    private final TenantValidation tenantValidation;
    private final InstitutionRepository institutionRepository;

    public Long lengthCourses(){

        Long institutionId = SecurityUtils.getInstitutionId();
        tenantValidation.validateInstitution(institutionId);

        return courseRepository.lengthCourses(institutionId);
    }
}
