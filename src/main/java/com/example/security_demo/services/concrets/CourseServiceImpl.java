package com.example.security_demo.services.concrets;

import com.example.security_demo.entities.Course;
import com.example.security_demo.entities.CourseDefinition;
import com.example.security_demo.repositories.CourseDefinitionRepository;
import com.example.security_demo.repositories.CourseRepository;
import com.example.security_demo.services.abstracts.CourseService;
import com.example.security_demo.services.dtos.requests.course.CourseCreateRequest;
import com.example.security_demo.services.dtos.requests.course.CourseUpdateRequest;
import com.example.security_demo.services.dtos.response.course.CourseResponse;
import com.example.security_demo.services.mappers.CourseMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final CourseDefinitionRepository courseDefinitionRepository;
    private final CourseMapper courseMapper;


    @Override
    @Transactional
    public CourseResponse createCourse(CourseCreateRequest request) {

        CourseDefinition definition = courseDefinitionRepository.findById(request.getCourseDefinitionId())
                .orElseThrow(()->new RuntimeException("courseDefinitionId not found"));

        Course newCourse = courseMapper.toEntity(request);
        newCourse.setCourseDefinition(definition);

        Course savedCourse =courseRepository.save(newCourse);

        return courseMapper.toResponse(savedCourse);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponse getCourseById(Long id) {

        Course course =courseRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Course not found"));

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
                .orElseThrow(()->new RuntimeException("Course not found"));



        if (request.getMaxStudents() == null
                && request.getCourseType() == null
                && request.getSemester() == null
                && request.getActive() == null) {

            throw new RuntimeException("At least one field must be provided");
        }

        courseMapper.updateEntity(request,course);

        return courseMapper.toResponse(course);
    }

    @Override
    @Transactional
    public void deleteCourse(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Course not found"));
        courseRepository.delete(course);
    }
}
