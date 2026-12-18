package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.DuplicateResourceException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.CourseDefinition;
import com.example.security_demo.repositories.CourseDefinitionRepository;
import com.example.security_demo.services.abstracts.CourseDefinitionService;
import com.example.security_demo.services.dtos.requests.course_definition.CourseDefinitionCreateRequest;
import com.example.security_demo.services.dtos.requests.course_definition.CourseDefinitionUpdateRequest;
import com.example.security_demo.services.dtos.response.course_definition.CourseDefinitionResponse;
import com.example.security_demo.services.mappers.CourseDefinitionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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

        requireAdmin();

        if(courseDefinitionRepository.existsByCode(request.getCode())){
            throw new DuplicateResourceException("This code is already registered.");
        }

        CourseDefinition courseDefinition = courseDefinitionMapper.toEntity(request);
        courseDefinitionRepository.save(courseDefinition);


        return courseDefinitionMapper.toResponse(courseDefinition);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseDefinitionResponse getCourseDefinitionById(Long id) {

        CourseDefinition courseDefinition = courseDefinitionRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("courseDefinition id not found"));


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

        requireAdmin();

        CourseDefinition courseDefinition = courseDefinitionRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("course definition not found"));

        if (request.getCode() != null
                && !request.getCode().equals(courseDefinition.getCode())
                && courseDefinitionRepository.existsByCode(request.getCode())) {

            throw new DuplicateResourceException("This course code is already registered");
        }

        if (request.getName() == null
                && request.getCode() == null
                && request.getDescription() == null) {

            throw new BusinessException("At least one field must be provided");
        }
        courseDefinitionMapper.updateEntity(request,courseDefinition);

        return courseDefinitionMapper.toResponse(courseDefinition);
    }

    @Override
    @Transactional
    public void deactivateCourseDefinition(Long id) {

        requireAdmin();

        CourseDefinition courseDefinition = courseDefinitionRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Course definition not found"));

        if (!courseDefinition.isActive()) {
            throw new BusinessException("Course definition is already inactive");
        }

        courseDefinition.setActive(false);
    }

    @Override
    @Transactional
    public void activateCourseDefinition(Long id) {

        requireAdmin();

        CourseDefinition courseDefinition = courseDefinitionRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Course definition not found"));

        if (courseDefinition.isActive()) {
            throw new BusinessException("Course definition is already active");
        }

        courseDefinition.setActive(true);
    }

    private void requireAdmin() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isAdmin = authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ADMIN"));

        if (!isAdmin) {
            throw new AccessDeniedException(
                    "You are not authorized to perform this operation"
            );
        }
    }
}
