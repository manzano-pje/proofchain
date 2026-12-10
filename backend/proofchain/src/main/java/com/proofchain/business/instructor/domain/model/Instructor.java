package com.proofchain.business.instructor.domain.model;

import com.proofchain.admin.institution.domain.model.Institution;
import com.proofchain.business.course.domain.model.Course;
import com.proofchain.business.courseClass.domain.model.CourseClass;
import com.proofchain.user.domain.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table(name = "tb_instructors")
public class Instructor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idInstructor;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "institution_id")
    private Institution institution;

    @ManyToOne
    @JoinColumn(name = "course_id")
    private Course course;

    @OneToMany(mappedBy = "instructor")
    private List<CourseClass> courseClasses;

    private boolean isActive;
    private Instant createdAt;
    private Instant deletedAt;

}
