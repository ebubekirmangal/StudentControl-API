package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.DuplicateResourceException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Assignment;
import com.example.security_demo.entities.AssignmentSubmission;
import com.example.security_demo.entities.Enrollment;
import com.example.security_demo.entities.enums.EnrollmentStatus;
import com.example.security_demo.entities.enums.StudentSubmissionStatus;
import com.example.security_demo.entities.enums.TeacherReviewStatus;
import com.example.security_demo.repositories.AssignmentRepository;
import com.example.security_demo.repositories.AssignmentSubmissionRepository;
import com.example.security_demo.repositories.EnrollmentRepository;
import com.example.security_demo.services.abstracts.AssignmentSubmissionService;
import com.example.security_demo.services.dtos.requests.assignment_submission.AssignmentSubmissionCreateRequest;
import com.example.security_demo.services.dtos.requests.assignment_submission.AssignmentSubmissionUpdateRequest;
import com.example.security_demo.services.dtos.response.assignment_submission.AssignmentSubmissionResponse;
import com.example.security_demo.services.dtos.response.assignment_submission.AssignmentSubmissionReviewRequest;
import com.example.security_demo.services.mappers.AssignmentSubmissionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;



@Service
@RequiredArgsConstructor
public class AssignmentSubmissionServiceImpl implements AssignmentSubmissionService {

    private final AssignmentSubmissionRepository assSRepository;
    private final AssignmentSubmissionMapper assSMapper;
    private final EnrollmentRepository enrollmentRepository;
    private final AssignmentRepository assignmentRepository;

    @Override
    @Transactional
    public AssignmentSubmissionResponse submitAssignment(
            AssignmentSubmissionCreateRequest request) {

        Enrollment enrollment = enrollmentRepository.findById(request.getEnrollmentId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Enrollment not found"));

        Assignment assignment = assignmentRepository.findById(request.getAssignmentId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Assignment not found"));

        if (enrollment.getEnrollmentStatus() != EnrollmentStatus.ACTIVE) {
            throw new BusinessException("Enrollment is not active");
        }

        if (!enrollment.getCourse().getId()
                .equals(assignment.getCourse().getId())) {
            throw new BusinessException(
                    "Assignment does not belong to the student's course");
        }

        if (assSRepository.existsByEnrollment_IdAndAssignment_Id(
                enrollment.getId(), assignment.getId())) {
            throw new DuplicateResourceException(
                    "Assignment has already been submitted");
        }

        if (assignment.getDeadline() != null
                && LocalDateTime.now().isAfter(assignment.getDeadline())) {
            throw new BusinessException("Assignment deadline has passed");
        }

        AssignmentSubmission submission = assSMapper.toEntity(request);

        submission.setEnrollment(enrollment);
        submission.setAssignment(assignment);
        submission.setSubmittedAt(LocalDateTime.now());

        // Enum değerlerini kendi enum dosyalarına göre kontrol et.
        submission.setStudentStatus(StudentSubmissionStatus.SUBMITTED);
        submission.setTeacherStatus(TeacherReviewStatus.PENDING);

        AssignmentSubmission saved = assSRepository.save(submission);

        return assSMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AssignmentSubmissionResponse getSubmissionById(Long id) {

        AssignmentSubmission submission = assSRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Submission not found"));

        return assSMapper.toResponse(submission);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentSubmissionResponse> getAllSubmissions() {

        return assSMapper.toResponseList(assSRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentSubmissionResponse> getSubmissionsByStudentId(
            Long studentId) {

        List<AssignmentSubmission> submissions =
                assSRepository.findAllByEnrollment_Student_Id(studentId);

        return assSMapper.toResponseList(submissions);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentSubmissionResponse> getSubmissionsByAssignmentId(
            Long assignmentId) {

        if (!assignmentRepository.existsById(assignmentId)) {
            throw new ResourceNotFoundException("Assignment not found");
        }

        List<AssignmentSubmission> submissions =
                assSRepository.findAllByAssignment_Id(assignmentId);

        return assSMapper.toResponseList(submissions);
    }

    @Override
    @Transactional
    public AssignmentSubmissionResponse updateSubmission(
            Long id,
            AssignmentSubmissionUpdateRequest request) {

        AssignmentSubmission submission = assSRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Submission not found"));

        if (submission.getAssignment().getDeadline() != null
                && LocalDateTime.now().isAfter(
                submission.getAssignment().getDeadline())) {
            throw new BusinessException("Assignment deadline has passed");
        }

        assSMapper.updateEntity(request, submission);

        submission.setSubmittedAt(LocalDateTime.now());

        // Yeniden teslim edildiğinde değerlendirme beklemeye alınır.
        submission.setScore(null);
        submission.setFeedback(null);
        submission.setTeacherStatus(TeacherReviewStatus.PENDING);

        AssignmentSubmission updated = assSRepository.save(submission);

        return assSMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public AssignmentSubmissionResponse reviewSubmission(
            Long id,
            AssignmentSubmissionReviewRequest request) {

        AssignmentSubmission submission = assSRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Submission not found"));

        Integer maxScore = submission.getAssignment().getMaxScore();

        if (maxScore != null && request.getScore() > maxScore) {
            throw new BusinessException(
                    "Score cannot be greater than maximum score");
        }

        submission.setScore(request.getScore());
        submission.setFeedback(request.getFeedback());
        submission.setTeacherStatus(request.getTeacherStatus());

        AssignmentSubmission updated = assSRepository.save(submission);

        return assSMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteSubmission(Long id) {

        AssignmentSubmission submission = assSRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Submission not found"));

        assSRepository.delete(submission);
    }
}

