package com.proofchain.business.courseClass.infrastructure.repository;

import com.proofchain.business.courseClass.domain.model.CourseClass;
import com.proofchain.business.courseClass.interfaces.dto.response.RecentCourseClassReturn;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


/**
 * CourseRepository
 *
 * Função no sistema:
 * Responsável por fornecer operações de persistência e consulta da entidade Course,
 * incluindo suporte a isolamento por instituição (multi-tenant lógico).
 *
 * Estrutura atual:
 * Interface de repositório baseada em Spring Data JPA.
 * Expõe métodos de consulta filtrados por institutionId para garantir escopo de tenant.
 *
 * Fluxo:
 * 1. Camada de aplicação solicita operações de leitura ou escrita
 * 2. Spring Data executa queries derivadas automaticamente
 * 3. Retorna entidades Course ou estados booleanos conforme necessidade
 *
 * Integração no sistema:
 * Utilizado pelos handlers da camada de aplicação (CreateCourseHandler, UpdateCourseHandler,
 * ListAllCourseHandler, ListOneCourseHandler) para acesso ao banco de dados.
 */

@Repository
public interface CourseClassRepository extends JpaRepository<CourseClass, Long> {

    @Query("""
        SELECT cc
        FROM CourseClass cc
        WHERE cc.id = :courseClassId
          AND cc.institution.id = :institutionId
          AND cc.institution.deletedAt IS NULL
        """)
    Optional<CourseClass> findByIdAndInstitution(
            @Param("courseClassId") Long courseClassId,
            @Param("institutionId") Long institutionId
    );

    @Query("""
        SELECT DISTINCT cc
        FROM CourseClass cc
        LEFT JOIN FETCH cc.participants p
        LEFT JOIN FETCH cc.instructor i
        LEFT JOIN FETCH i.user u
        LEFT JOIN FETCH cc.course c
        WHERE cc.institution.id = :institutionId
          AND cc.institution.deletedAt IS NULL
        ORDER BY u.name ASC, c.name ASC
        """)
    List<CourseClass> findAllByInstitution_IdAndInstitution_DeletedAtIsNullOrderByUser_NameAscCourse_NameAsc(
            @Param("institutionId") Long institutionId);

    boolean existsByCourse_idAndInstitution_IdAndInstitution_DeletedAtIsNullAndIsActiveTrue(
            Long courseId,
            Long institutionID
            );

    boolean existsByCourse_idAndInstructor_IdInstructorAndInstitution_IdAndInstitution_DeletedAtIsNull(
            Long courseId,
            Long instructorId,
            Long institutionId
    );

    @Query("""
            SELECT COUNT(c)
            FROM CourseClass c
            WHERE c.institution.id = :institutionId
            AND c.isActive = true
            """)
    Long lengthCourseClass(@Param("institutionId") Long institutionId);

    @Query("""
            SELECT new com.proofchain.business.courseClass.interfaces.dto.response.RecentCourseClassReturn(
                   cc.id, c.name, cc.startIn, cc.finishIn)
            FROM CourseClass cc
            INNER JOIN cc.course c
            WHERE cc.institution.id =:institutionId
            AND cc.isActive = true
            ORDER BY cc.createAt DESC, c.name ASC
            """)
    List<RecentCourseClassReturn> listRecentClasses(@Param("institutionId")
                                                    Long institutionId,
                                                    Pageable page
                                                    );
}
