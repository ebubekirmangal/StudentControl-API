package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Course;
import com.example.security_demo.entities.CourseResource;
import com.example.security_demo.entities.enums.CourseResourceStatus;
import com.example.security_demo.repositories.CourseRepository;
import com.example.security_demo.repositories.CourseResourceRepository;
import com.example.security_demo.services.abstracts.CourseResourceService;
import com.example.security_demo.services.dtos.requests.course_resource.CourseResourceCreateRequest;
import com.example.security_demo.services.dtos.requests.course_resource.CourseResourceUpdateRequest;
import com.example.security_demo.services.dtos.response.course_resource.CourseResourceResponse;
import com.example.security_demo.services.mappers.CourseResourceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseResourceServiceImpl implements CourseResourceService {

    private final CourseResourceRepository courseResourceRepository;
    private final CourseResourceMapper courseResourceMapper;
    private final CourseRepository courseRepository;

    @Override
    @Transactional
    public CourseResourceResponse createResource(CourseResourceCreateRequest request) {

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found id: "+request.getCourseId()));

        if (!course.isActive()) {
            throw new IllegalStateException("Cannot add resource to inactive course");
        }

        CourseResource courseResource = courseResourceMapper.toEntity(request);
        courseResource.setCourse(course);

        CourseResource savedResource = courseResourceRepository.save(courseResource);

        return courseResourceMapper.toResponse(savedResource);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResourceResponse getResourceById(Long id) {

        CourseResource courseResource = courseResourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course resource not found id: "+ id));

        if (courseResource.getStatus() == CourseResourceStatus.DELETED) {
            throw new ResourceNotFoundException("Course resource not found id: " + id);
        }
        return courseResourceMapper.toResponse(courseResource);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResourceResponse> getAllResources() {

        List<CourseResource> resources =
                courseResourceRepository.findAllByStatus(CourseResourceStatus.ACTIVE);

        return courseResourceMapper.toResponseList(resources);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResourceResponse> getResourcesByCourseId(Long courseId) {

        if (!courseRepository.existsById(courseId)) {
            throw new ResourceNotFoundException("Course not found id: " + courseId);
        }

        List<CourseResource> resources =
                courseResourceRepository.findAllByCourse_IdAndStatus(
                        courseId,
                        CourseResourceStatus.ACTIVE
                );

        return courseResourceMapper.toResponseList(resources);
    }

    @Override
    @Transactional
    public CourseResourceResponse updateResource(Long id, CourseResourceUpdateRequest request) {

        CourseResource courseResource = courseResourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course resource not found id: "+id));

        if (courseResource.getStatus() == CourseResourceStatus.DELETED) {
            throw new IllegalStateException("Deleted resource cannot be updated");
        }

        courseResourceMapper.updateEntity(request, courseResource);


        return courseResourceMapper.toResponse(courseResource);
    }

    @Override
    @Transactional
    public void deleteResource(Long id) {

        CourseResource courseResource = courseResourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Course resource not found id: " + id
                ));

        if (courseResource.getStatus() == CourseResourceStatus.DELETED) {
            throw new IllegalStateException("Resource already deleted");
        }

        courseResource.setStatus(CourseResourceStatus.DELETED);
    }
}
