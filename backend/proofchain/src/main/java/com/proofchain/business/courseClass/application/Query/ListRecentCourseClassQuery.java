package com.proofchain.business.courseClass.application.Query;

import com.proofchain.business.courseClass.infrastructure.repository.CourseClassRepository;
import com.proofchain.business.courseClass.interfaces.dto.response.RecentCourseClassReturn;
import com.proofchain.shared.security.SecurityUtils;
import com.proofchain.shared.util.TenantValidation;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ListRecentCourseClassQuery {


    private final CourseClassRepository courseClassRepository;
    private final TenantValidation tenantValidation;


    public List<RecentCourseClassReturn> recentClasses(){

        Long institutionId = SecurityUtils.getInstitutionId();
        tenantValidation.validateInstitution(institutionId);

        List<RecentCourseClassReturn> listRecentClasses = courseClassRepository.listRecentClasses(institutionId, Pageable.ofSize(4));

        return listRecentClasses
                .stream()
                .toList();
    }
}
