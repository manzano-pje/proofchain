package com.proofchain.business.participant.infrastructure.repository;

import com.proofchain.business.participant.domain.model.Participant;
import com.proofchain.business.participant.interfaces.dto.response.ParticipantOptionResponse;
import com.proofchain.business.participant.interfaces.dto.response.ParticipantResponse;
import com.proofchain.business.participant.interfaces.dto.response.ParticipantSumaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParticipantRepository extends JpaRepository<Participant, Long> {

    boolean existsByIdAndInstitutionIdAndInstitutionDeletedAtIsNull(Long id, Long institutionId);
    boolean existsByCpfAndInstitutionIdAndInstitutionDeletedAtIsNull(String cpf, Long institutionId);
    Optional<Participant> findByIdAndInstitutionId(Long id, Long institutionId);

    @Query("""
        SELECT p
        FROM Participant p
        WHERE p.id = :participantId
          AND p.institution.id = :institutionId
          AND p.institution.deletedAt IS NULL
          AND p.deletedAt IS NULL
          AND p.isActive = true
        """)
    Optional<Participant> findActiveByIdAndInstitution(
            @Param("participantId") Long participantId,
            @Param("institutionId") Long institutionId
    );

    @Query("""
        SELECT new com.proofchain.business.participant.interfaces.dto.response.ParticipantOptionResponse(
            p.id, p.name
        )
        FROM Participant p
        WHERE p.deletedAt IS NULL
          AND p.institution.id = :institutionId
          AND p.institution.deletedAt IS NULL
          AND p.isActive = true
        ORDER BY p.name ASC
        """)
    List<ParticipantOptionResponse> listActiveParticipantsByInstitution(
            @Param("institutionId") Long institutionId
    );

    @Query("""
        SELECT new com.proofchain.business.participant.interfaces.dto.response.ParticipantSumaryResponse(
            p.id,
            p.name,
            p.email,
            p.phone,
            p.isActive,
            COALESCE(c.name, '')
        )
        FROM Participant p
        LEFT JOIN p.courseClasses cl
        LEFT JOIN cl.course c
        WHERE p.deletedAt IS NULL
          AND p.institution.id = :institutionId
        """)
    Page<ParticipantSumaryResponse> listParticipantSumary(@Param("institutionId") Long institutionId, Pageable pageable);

    @Query("""
            SELECT COUNT(p) 
            FROM Participant p
            WHERE p.institution.id = :institutionId 
            and p.deletedAt IS null
            """)
    Long lengthParticipant(@Param("institutionId") Long institutionId);
}
