package com.proofchain.business.courseClass.application.Query;

import com.proofchain.business.courseClass.infrastructure.repository.CourseClassRepository;
import com.proofchain.business.courseClass.interfaces.dto.response.RecentCourseClassReturn;
import com.proofchain.shared.security.SecurityUtils;
import com.proofchain.shared.util.TenantValidation;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class recentClassesQuery {


    private final CourseClassRepository courseClassRepository;
    private final TenantValidation tenantValidation;


    public List<RecentCourseClassReturn> recentClasses(){

        Long institutionId = SecurityUtils.getInstitutionId();
        tenantValidation.validateInstitution(institutionId);


        return null;
    }
}
