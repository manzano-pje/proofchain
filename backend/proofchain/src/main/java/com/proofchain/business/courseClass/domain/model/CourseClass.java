package com.proofchain.business.courseClass.domain.model;

import com.proofchain.business.course.domain.model.Course;
import com.proofchain.admin.institution.domain.model.Institution;
import com.proofchain.business.instructor.domain.model.Instructor;
import com.proofchain.business.participant.domain.model.Participant;
import com.proofchain.user.domain.model.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor

@Getter
@Setter
@ToString
@Table(name = "tb_CourseClass")
public class CourseClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

//    @Column(nullable = false)
//    private Long number;

    @ManyToOne
    @JoinColumn(name = "idInstructor", nullable = false)
    private Instructor instructor;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToMany
    @JoinTable(
            name = "tb_course_class_participant",
            joinColumns = @JoinColumn(name = "course_Class_id"),
            inverseJoinColumns = @JoinColumn(name = "participant_id")
    )
    private List<Participant> participants;

    @CreationTimestamp
    private Instant createAt;

    // TODO: inserir campo startIn
    //    private Instant startIn;
    private Instant finishIn;

    @UpdateTimestamp
    private Instant updateAt;

    private boolean isActive;

    /////// RELACIONAMENTO ///////

    // EM Instituition
    @ManyToOne
    @JoinColumn(name = "institution_id")
    private Institution institution;

}
