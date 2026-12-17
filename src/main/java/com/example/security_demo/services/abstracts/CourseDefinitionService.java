package com.example.security_demo.services.abstracts;

import com.example.security_demo.services.dtos.requests.course_definition.CourseDefinitionCreateRequest;
import com.example.security_demo.services.dtos.requests.course_definition.CourseDefinitionUpdateRequest;
import com.example.security_demo.services.dtos.response.course_definition.CourseDefinitionResponse;

import java.util.List;

public interface CourseDefinitionService {

    CourseDefinitionResponse createCourseDefinition(CourseDefinitionCreateRequest request);

    CourseDefinitionResponse getCourseDefinitionById(Long id);

    List<CourseDefinitionResponse> getAllCourseDefinitions();

    CourseDefinitionResponse updateCourseDefinition(Long id, CourseDefinitionUpdateRequest request);

    void deactivateCourseDefinition(Long id);

    void activateCourseDefinition(Long id);
}
