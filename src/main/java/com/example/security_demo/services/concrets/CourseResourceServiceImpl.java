package com.example.security_demo.services.concrets;

import com.example.security_demo.repositories.CourseResourceRepository;
import com.example.security_demo.services.abstracts.CourseResourceService;
import com.example.security_demo.services.dtos.requests.course_resource.CourseResourceCreateRequest;
import com.example.security_demo.services.dtos.requests.course_resource.CourseResourceUpdateRequest;
import com.example.security_demo.services.dtos.response.course_resource.CourseResourceResponse;
import com.example.security_demo.services.mappers.CourseResourceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseResourceServiceImpl implements CourseResourceService {

    private final CourseResourceRepository courseResourceRepository;
    private final CourseResourceMapper courseResourceMapper;


    @Override
    public CourseResourceResponse createResource(CourseResourceCreateRequest request) {
        return null;
    }

    @Override
    public CourseResourceResponse getResourceById(Long id) {
        return null;
    }

    @Override
    public List<CourseResourceResponse> getAllResources() {
        return List.of();
    }

    @Override
    public List<CourseResourceResponse> getResourcesByCourseId(Long courseId) {
        return List.of();
    }

    @Override
    public CourseResourceResponse updateResource(Long id, CourseResourceUpdateRequest request) {
        return null;
    }

    @Override
    public void deleteResource(Long id) {

    }
}
