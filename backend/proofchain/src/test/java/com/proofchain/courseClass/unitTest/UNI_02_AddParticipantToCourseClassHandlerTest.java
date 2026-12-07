package com.proofchain.courseClass.unitTest;

import com.proofchain.business.courseClass.application.handler.AddParticipantToCourseClassHandler;
import com.proofchain.business.courseClass.domain.model.CourseClass;
import com.proofchain.business.courseClass.infrastructure.repository.CourseClassRepository;
import com.proofchain.business.participant.domain.model.Participant;
import com.proofchain.business.participant.infrastructure.repository.ParticipantRepository;
import com.proofchain.shared.exception.AlreadyExistsException;
import com.proofchain.shared.exception.BusinessException;
import com.proofchain.shared.exception.NotFoundException;
import com.proofchain.shared.exception.messages.CouseClassMessages;
import com.proofchain.shared.security.SecurityUtils;
import com.proofchain.shared.util.TenantValidation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UNI_02_AddParticipantToCourseClassHandlerTest {

    @Mock
    private CourseClassRepository courseClassRepository;

    @Mock
    private ParticipantRepository participantRepository;

    @Mock
    private TenantValidation tenantValidation;

    @InjectMocks
    private AddParticipantToCourseClassHandler handler;

    private CourseClass courseClass;
    private Participant participant;

    @BeforeEach
    void setUp() {
        courseClass = new CourseClass();
        courseClass.setId(8L);
        courseClass.setActive(true);
        courseClass.setParticipants(new ArrayList<>());

        participant = new Participant();
        participant.setId(12L);
        participant.setActive(true);
    }

    @Test
    void shouldEnrollActiveParticipantInInstitutionCourseClass() {
        try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::getInstitutionId).thenReturn(3L);
            when(courseClassRepository.findByIdAndInstitution(8L, 3L))
                    .thenReturn(Optional.of(courseClass));
            when(participantRepository.findActiveByIdAndInstitution(12L, 3L))
                    .thenReturn(Optional.of(participant));

            handler.addParticipant(8L, 12L);

            assertEquals(1, courseClass.getParticipants().size());
            assertEquals(12L, courseClass.getParticipants().get(0).getId());
            verify(courseClassRepository).save(courseClass);
            verify(tenantValidation).validateInstitution(3L);
        }
    }

    @Test
    void shouldRejectEnrollmentInInactiveCourseClass() {
        courseClass.setActive(false);

        try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::getInstitutionId).thenReturn(3L);
            when(courseClassRepository.findByIdAndInstitution(8L, 3L))
                    .thenReturn(Optional.of(courseClass));

            assertThrows(BusinessException.class, () -> handler.addParticipant(8L, 12L));

            verify(participantRepository, never()).findActiveByIdAndInstitution(any(), any());
            verify(courseClassRepository, never()).save(any());
        }
    }

    @Test
    void shouldRejectParticipantOutsideInstitutionOrInactive() {
        try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::getInstitutionId).thenReturn(3L);
            when(courseClassRepository.findByIdAndInstitution(8L, 3L))
                    .thenReturn(Optional.of(courseClass));
            when(participantRepository.findActiveByIdAndInstitution(12L, 3L))
                    .thenReturn(Optional.empty());

            assertThrows(NotFoundException.class, () -> handler.addParticipant(8L, 12L));

            verify(courseClassRepository, never()).save(any());
        }
    }

    @Test
    void shouldRejectDuplicateEnrollment() {
        courseClass.getParticipants().add(participant);

        try (MockedStatic<SecurityUtils> securityUtils = mockStatic(SecurityUtils.class)) {
            securityUtils.when(SecurityUtils::getInstitutionId).thenReturn(3L);
            when(courseClassRepository.findByIdAndInstitution(8L, 3L))
                    .thenReturn(Optional.of(courseClass));
            when(participantRepository.findActiveByIdAndInstitution(12L, 3L))
                    .thenReturn(Optional.of(participant));

            AlreadyExistsException exception = assertThrows(
                    AlreadyExistsException.class,
                    () -> handler.addParticipant(8L, 12L)
            );

            assertEquals(CouseClassMessages.PARTICIPANT_ALREADY_ENROLLED, exception.getMessage());
            verify(courseClassRepository, never()).save(any());
        }
    }
}
