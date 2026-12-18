package com.example.security_demo.services.mappers;

import com.example.security_demo.entities.AssignmentSubmission;
import com.example.security_demo.services.dtos.requests.assignment_submission.AssignmentSubmissionCreateRequest;
import com.example.security_demo.services.dtos.requests.assignment_submission.AssignmentSubmissionUpdateRequest;
import com.example.security_demo.services.dtos.response.assignment_submission.AssignmentSubmissionResponse;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AssignmentSubmissionMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "enrollment", ignore = true)
    @Mapping(target = "assignment", ignore = true)
    @Mapping(target = "submittedAt", ignore = true)
    @Mapping(target = "score", ignore = true)
    @Mapping(target = "feedback", ignore = true)
    @Mapping(target = "studentStatus", ignore = true)
    @Mapping(target = "teacherStatus", ignore = true)
    AssignmentSubmission toEntity(AssignmentSubmissionCreateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy=NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "enrollment", ignore = true)
    @Mapping(target = "assignment", ignore = true)
    @Mapping(target = "submittedAt", ignore = true)
    @Mapping(target = "score", ignore = true)
    @Mapping(target = "feedback", ignore = true)
    @Mapping(target = "studentStatus", ignore = true)
    @Mapping(target = "teacherStatus", ignore = true)
    void updateEntity(
            AssignmentSubmissionUpdateRequest request,
            @MappingTarget AssignmentSubmission submission
    );


    @Mapping(target = "enrollmentId", source = "enrollment.id")
    @Mapping(target = "studentId", source = "enrollment.student.id")
    @Mapping(
            target = "studentName",
            expression = "java(submission.getEnrollment().getStudent().getUser().getFirstName() + \" \" + submission.getEnrollment().getStudent().getUser().getLastName())"
    )
    @Mapping(target = "assignmentId", source = "assignment.id")
    @Mapping(target = "assignmentTitle", source = "assignment.title")
    @Mapping(target = "courseId", source = "assignment.course.id")
    @Mapping(target = "courseName", source = "assignment.course.courseDefinition.name")
    @Mapping(target = "maxScore", source = "assignment.maxScore")
    @Mapping(target = "deadline", source = "assignment.deadline")
    AssignmentSubmissionResponse toResponse(AssignmentSubmission submission);


    List<AssignmentSubmissionResponse> toResponseList(
            List<AssignmentSubmission> submissions
    );
}

