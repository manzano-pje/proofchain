package com.proofchain.business.courseClass.interfaces.dto.response;

import com.proofchain.business.courseClass.domain.model.CourseClass;
import com.proofchain.business.participant.domain.model.Participant;

import java.time.Instant;
import java.util.List;

public record ListCourseClassReturn(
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

    public static ListCourseClassReturn from(CourseClass listCourseClass) {
        List<Long> participantIds = List.of();
        if (listCourseClass.getParticipants() != null) {
            participantIds = listCourseClass.getParticipants().stream()
                    .map(Participant::getId)
                    .toList();
        }

        Long userId = null;
        String userName = null;
        if (listCourseClass.getInstructor() != null
                && listCourseClass.getInstructor().getUser() != null) {
            userId = listCourseClass.getInstructor().getUser().getId();
            userName = listCourseClass.getInstructor().getUser().getName();
        }

        Long courseId = null;
        String courseName = null;
        if (listCourseClass.getCourse() != null) {
            courseId = listCourseClass.getCourse().getId();
            courseName = listCourseClass.getCourse().getName();
        }

        return new ListCourseClassReturn(
                listCourseClass.getId(),
                userId,
                userName,
                courseId,
                courseName,
                participantIds,
                listCourseClass.getCreateAt(),
                listCourseClass.getUpdateAt(),
                listCourseClass.isActive()
        );
    }
}
