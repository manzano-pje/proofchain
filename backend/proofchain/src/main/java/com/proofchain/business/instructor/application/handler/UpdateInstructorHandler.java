package com.proofchain.business.instructor.application.handler;

import com.proofchain.business.course.domain.model.Course;
import com.proofchain.business.course.infrastructure.repository.CourseRepository;
import com.proofchain.business.instructor.application.command.UpdateInstructorCommand;
import com.proofchain.business.instructor.domain.model.Instructor;
import com.proofchain.business.instructor.insfrastructure.repository.InstructorRepository;
import com.proofchain.shared.exception.NotFoundException;
import com.proofchain.shared.exception.messages.CourseMessages;
import com.proofchain.shared.exception.messages.InstructorMessages;
import com.proofchain.shared.security.SecurityUtils;
import com.proofchain.shared.util.TenantValidation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UpdateInstructorHandler {

    private final InstructorRepository instructorRepository;
    private final TenantValidation tenantValidation;
    private final CourseRepository courseRepository;

    public void updateInstructor(Long id, UpdateInstructorCommand command) {

        /*
         * =========================================================
         * CONTEXTO DE INSTITUIÇÃO (TENANT)
         * =========================================================
         */
        Long institutionId = SecurityUtils.getInstitutionId();
        tenantValidation.validateInstitution(institutionId);

        /*
         * =========================================================
         * CARREGAR DADOS DE CURSO
         * =========================================================
         */

        Optional<Course> courseOptional = courseRepository.findByIdAndInstitutionId(command.getIdCourse(), institutionId);
        if(courseOptional.isEmpty()){
            throw new NotFoundException(CourseMessages.COURSE_NOT_FOUND);
        }

        /*
         * =========================================================
         * ATUALIZAÇÃO DE INSTRUTOR
         * =========================================================
         */
        var instructor = instructorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(InstructorMessages.INSTRUCTOR_NOT_FOUND));

        instructor.setIdInstructor(id);
        instructor.setCourse(courseOptional.get());
        instructor.setActive(command.isActive());

        instructorRepository.save(instructor);
    }

}
