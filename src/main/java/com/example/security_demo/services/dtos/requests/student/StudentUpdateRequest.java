package com.example.security_demo.services.dtos.requests.student;

import com.example.security_demo.entities.enums.EducationTrack;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentUpdateRequest {

    private EducationTrack EducationTrack;
}
