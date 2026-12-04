package com.example.security_demo.services.abstracts;

import com.example.security_demo.services.dtos.requests.course_resource.CourseResourceCreateRequest;
import com.example.security_demo.services.dtos.requests.course_resource.CourseResourceUpdateRequest;
import com.example.security_demo.services.dtos.response.course_resource.CourseResourceResponse;

import java.util.List;

public interface CourseResourceService {

    CourseResourceResponse createResource(CourseResourceCreateRequest request);

    CourseResourceResponse getResourceById(Long id);

    List<CourseResourceResponse> getAllResources();

    List<CourseResourceResponse> getResourcesByCourseId(Long courseId);

    CourseResourceResponse updateResource(
            Long id,
            CourseResourceUpdateRequest request
    );

    void deleteResource(Long id);
}
