package com.example.security_demo.services.concrets;

import com.example.security_demo.entities.Course;
import com.example.security_demo.entities.CourseDefinition;
import com.example.security_demo.repositories.CourseDefinitionRepository;
import com.example.security_demo.services.abstracts.CourseDefinitionService;
import com.example.security_demo.services.dtos.requests.course_definition.CourseDefinitionCreateRequest;
import com.example.security_demo.services.dtos.requests.course_definition.CourseDefinitionUpdateRequest;
import com.example.security_demo.services.dtos.response.course_definition.CourseDefinitionResponse;
import com.example.security_demo.services.mappers.CourseDefinitionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseDefinitionServiceImpl implements CourseDefinitionService {

    private final CourseDefinitionRepository courseDefinitionRepository;
    private final CourseDefinitionMapper courseDefinitionMapper;

    @Override
    @Transactional
    public CourseDefinitionResponse createCourseDefinition(CourseDefinitionCreateRequest request) {

        if(courseDefinitionRepository.existsByCode(request.getCode())){
            throw new RuntimeException("This code is already registered.");
        }

        CourseDefinition courseDefinition = courseDefinitionMapper.toEntity(request);
        courseDefinitionRepository.save(courseDefinition);


        return courseDefinitionMapper.toResponse(courseDefinition);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseDefinitionResponse getCourseDefinitionById(Long id) {

        CourseDefinition courseDefinition = courseDefinitionRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("courseDefinition id not found"));


        return courseDefinitionMapper.toResponse(courseDefinition);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseDefinitionResponse> getAllCourseDefinitions() {

        List<CourseDefinition> courseDefinitions = courseDefinitionRepository.findAll();

        return courseDefinitions.stream().map(courseDefinitionMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public CourseDefinitionResponse updateCourseDefinition(Long id, CourseDefinitionUpdateRequest request) {

        CourseDefinition courseDefinition = courseDefinitionRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("courseDefinition id not found"));

        if (request.getCode() != null
                && !request.getCode().equals(courseDefinition.getCode())
                && courseDefinitionRepository.existsByCode(request.getCode())) {

            throw new RuntimeException("This course code is already registered");
        }

        if (request.getName() == null
                && request.getCode() == null
                && request.getDescription() == null) {

            throw new RuntimeException("At least one field must be provided");
        }
        courseDefinitionMapper.updateEntity(request,courseDefinition);

        return courseDefinitionMapper.toResponse(courseDefinition);
    }

    @Override
    @Transactional
    public void deleteCourseDefinition(Long id) {

        CourseDefinition courseDefinition = courseDefinitionRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("courseDefinition id not found"));
        if (!courseDefinition.getCourses().isEmpty()) {
            throw new RuntimeException(
                    "Cannot delete course definition because it has associated courses."
            );
        }

        courseDefinitionRepository.delete(courseDefinition);
    }
}
