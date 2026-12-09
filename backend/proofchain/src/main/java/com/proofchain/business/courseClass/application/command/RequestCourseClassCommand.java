package com.proofchain.business.courseClass.application.command;

import com.proofchain.business.courseClass.interfaces.dto.request.RequestCourseClassDto;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestCourseClassCommand {

    @Column(nullable = false)
    private Long idInstructor;

    @Column(nullable = false)
    private Long idCourse;


    public RequestCourseClassCommand(RequestCourseClassDto dto){
        this.idInstructor = dto.getIdInstructor();
        this.idCourse = dto.getIdCourse();
    }

}

// lista de usuários
// qual o
