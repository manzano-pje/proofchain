package com.proofchain.business.courseClass.interfaces.dto.response;

import com.proofchain.business.courseClass.domain.model.CourseClass;

import java.time.Instant;
import java.util.List;

public record CourseClassReturn(
            Long id,
            Long userId,
            String userName,
            Long courseId,
            String courseName,
            List<Long> participantIds,
            Instant createAt,
            Instant updateAt,
            Boolean isActive
    ) {

    public CourseClassReturn(CourseClass courseClass) {
        this(
            courseClass.getId(),
            courseClass.getInstructor() != null ? courseClass.getInstructor().getIdInstructor() : null,
            courseClass.getInstructor() != null && courseClass.getInstructor().getUser() != null
                    ? courseClass.getInstructor().getUser().getName() : null,
            courseClass.getCourse() != null ? courseClass.getCourse().getId() : null,
            courseClass.getCourse() != null ? courseClass.getCourse().getName() : null,
            courseClass.getParticipants() != null
                    ? courseClass.getParticipants().stream().map(p -> p.getId()).toList()
                    : List.of(),
            courseClass.getCreateAt(),
            courseClass.getUpdateAt(),
            courseClass.isActive()
        );
    }
}
/*

 */