package com.proofchain.business.instructor.application.command;

import com.proofchain.business.instructor.interfaces.dto.request.UpdateInstructor;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UpdateInstructorCommand {

    private Long idCourse;
    private boolean isActive;

    public UpdateInstructorCommand(UpdateInstructor dto) {
        this.idCourse = dto.getIdCourse();
        this.isActive = dto.isActive();
    }
}
