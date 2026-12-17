package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Course;
import com.example.security_demo.entities.CourseDefinition;
import com.example.security_demo.entities.enums.EnrollmentStatus;
import com.example.security_demo.repositories.CourseDefinitionRepository;
import com.example.security_demo.repositories.CourseRepository;
import com.example.security_demo.repositories.EnrollmentRepository;
import com.example.security_demo.services.abstracts.CourseService;
import com.example.security_demo.services.dtos.requests.course.CourseCreateRequest;
import com.example.security_demo.services.dtos.requests.course.CourseUpdateRequest;
import com.example.security_demo.services.dtos.response.course.CourseResponse;
import com.example.security_demo.services.mappers.CourseMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final CourseDefinitionRepository courseDefinitionRepository;
    private final CourseMapper courseMapper;
    private final EnrollmentRepository enrollmentRepository;

    @Override
    @Transactional
    public CourseResponse createCourse(CourseCreateRequest request) {

        CourseDefinition definition = courseDefinitionRepository.findById(request.getCourseDefinitionId())
                .orElseThrow(()->new ResourceNotFoundException("courseDefinitionId not found"));

        if (!definition.isActive()) {
            throw new BusinessException("Cannot create course from inactive course definition");
        }

        Course newCourse = courseMapper.toEntity(request);
        newCourse.setCourseDefinition(definition);

        Course savedCourse =courseRepository.save(newCourse);

        return courseMapper.toResponse(savedCourse);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponse getCourseById(Long id) {

        Course course =courseRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Course not found"));

        return courseMapper.toResponse(course);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCourses() {

        List<Course> courses = courseRepository.findAll();

        return courses.stream().map(courseMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public CourseResponse updateCourse(Long id, CourseUpdateRequest request) {

        Course course = courseRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Course not found"));

        if (request.getMaxStudents() == null
                && request.getCourseType() == null
//                && request.getSemester() == null
                && request.getActive() == null) {

            throw new BusinessException("At least one field must be provided");
        }
        if(course.getMaxStudents() != null){

            long activeStudentCount = enrollmentRepository.countByCourse_IdAndEnrollmentStatus(course.getId(), EnrollmentStatus.ACTIVE);

            if (request.getMaxStudents() < activeStudentCount) {
                throw new BusinessException(
                        "Maximum student capacity cannot be lower than the current active student count. " +
                                "Current active students: " + activeStudentCount
                );
            }
        }

        courseMapper.updateEntity(request,course);

        return courseMapper.toResponse(course);
    }


    @Override
    @Transactional
    public void deactivateCourse(Long id) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Course not found"));

        if (!course.isActive()) {
            throw new BusinessException("Course is already inactive");
        }

        course.setActive(false);
    }

    @Override
    @Transactional
    public void activateCourse(Long id) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Course not found"));

        if (course.isActive()) {
            throw new BusinessException("Course is already active");
        }

        if (!course.getCourseDefinition().isActive()) {
            throw new BusinessException(
                    "Cannot activate course because its course definition is inactive");
        }

        course.setActive(true);
    }
}
