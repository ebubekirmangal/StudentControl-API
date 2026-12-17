package com.example.security_demo.services.abstracts;

import com.example.security_demo.services.dtos.requests.program_course.ProgramCourseCreateRequest;
import com.example.security_demo.services.dtos.requests.program_course.ProgramCourseUpdateRequest;
import com.example.security_demo.services.dtos.response.program_course.ProgramCourseResponse;

import java.util.List;

public interface ProgramCourseService {

    ProgramCourseResponse createProgramCourse(
            ProgramCourseCreateRequest request
    );

    ProgramCourseResponse updateProgramCourse(
            Long id,
            ProgramCourseUpdateRequest request
    );

    ProgramCourseResponse getProgramCourseById(Long id);

    List<ProgramCourseResponse> getAllProgramCourses();

    List<ProgramCourseResponse> getProgramCoursesByProgramId(Long programId);

    void deactivateProgramCourse(Long id);

    void activateProgramCourse(Long id);
}
