package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.DuplicateResourceException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Assignment;
import com.example.security_demo.entities.AssignmentSubmission;
import com.example.security_demo.entities.Enrollment;
import com.example.security_demo.entities.enums.*;
import com.example.security_demo.repositories.AssignmentRepository;
import com.example.security_demo.repositories.AssignmentSubmissionRepository;
import com.example.security_demo.repositories.EnrollmentRepository;
import com.example.security_demo.repositories.TeacherAssignmentRepository;
import com.example.security_demo.services.abstracts.AssignmentSubmissionService;
import com.example.security_demo.services.dtos.requests.assignment_submission.AssignmentSubmissionCreateRequest;
import com.example.security_demo.services.dtos.requests.assignment_submission.AssignmentSubmissionReviewRequest;
import com.example.security_demo.services.dtos.requests.assignment_submission.AssignmentSubmissionUpdateRequest;
import com.example.security_demo.services.dtos.response.assignment_submission.AssignmentSubmissionResponse;
import com.example.security_demo.services.mappers.AssignmentSubmissionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
    private final TeacherAssignmentRepository teacherAssignmentRepository;

    @Override
    @Transactional
    public AssignmentSubmissionResponse submitAssignment(
            Long assignmentId,
            AssignmentSubmissionCreateRequest request) {

        String email = getCurrentUserEmail();

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Assignment not found"));

        if (assignment.getAssignmentStatus() != AssignmentStatus.ACTIVE) {
            throw new BusinessException("Assignment is not active");
        }

        Enrollment enrollment = enrollmentRepository
                .findByStudent_User_EmailAndCourse_IdAndEnrollmentStatus(
                        email,
                        assignment.getCourse().getId(),
                        EnrollmentStatus.ACTIVE
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException("Active enrollment not found"));

        if (assSRepository.existsByEnrollment_IdAndAssignment_Id(
                enrollment.getId(), assignment.getId())) {
            throw new DuplicateResourceException(
                    "Assignment has already been submitted");
        }

        AssignmentSubmission submission = assSMapper.toEntity(request);

        LocalDateTime now = LocalDateTime.now();

        submission.setEnrollment(enrollment);
        submission.setAssignment(assignment);
        submission.setSubmittedAt(now);

        // Teslim zamanına göre öğrenci durumunu belirle.
        if (assignment.getDeadline() != null
                && now.isAfter(assignment.getDeadline())) {
            submission.setStudentStatus(StudentSubmissionStatus.LATE);
        } else {
            submission.setStudentStatus(StudentSubmissionStatus.SUBMITTED);
        }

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

        validateTeacherCourseAccess(
                submission.getAssignment().getCourse().getId()
        );

        return assSMapper.toResponse(submission);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentSubmissionResponse> getAllSubmissions() {

        if (!hasAuthority("ADMIN")) {
            throw new AccessDeniedException(
                    "Only admins can view all submissions");
        }

        return assSMapper.toResponseList(assSRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentSubmissionResponse> getSubmissionsByStudentId(
            Long studentId) {

        if (!hasAuthority("ADMIN")) {
            throw new AccessDeniedException(
                    "Only admins can view student submissions");
        }

        List<AssignmentSubmission> submissions =
                assSRepository.findAllByEnrollment_Student_Id(studentId);

        return assSMapper.toResponseList(submissions);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentSubmissionResponse> getMySubmissions() {

        String email = getCurrentUserEmail();

        List<AssignmentSubmission> submissions =
                assSRepository.findAllByEnrollment_Student_User_Email(email);

        return assSMapper.toResponseList(submissions);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentSubmissionResponse> getSubmissionsByAssignmentId(
            Long assignmentId) {

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Assignment not found"));

        validateTeacherCourseAccess(
                assignment.getCourse().getId()
        );

        return assSMapper.toResponseList(
                assSRepository.findAllByAssignment_Id(assignmentId)
        );
    }

    @Override
    @Transactional
    public AssignmentSubmissionResponse updateSubmission(
            Long id,
            AssignmentSubmissionUpdateRequest request) {

        String email = getCurrentUserEmail();

        AssignmentSubmission submission = assSRepository
                .findByIdAndEnrollment_Student_User_Email(id, email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Submission not found"));

        if (submission.getEnrollment().getEnrollmentStatus()
                != EnrollmentStatus.ACTIVE) {
            throw new BusinessException("Enrollment is not active");
        }

        if (submission.getAssignment().getAssignmentStatus()
                != AssignmentStatus.ACTIVE) {
            throw new BusinessException("Assignment is not active");
        }

        if (submission.getStudentStatus() != StudentSubmissionStatus.SUBMITTED
                && submission.getStudentStatus() != StudentSubmissionStatus.LATE) {
            throw new BusinessException("Submission cannot be updated");
        }

        if (submission.getTeacherStatus() == TeacherReviewStatus.REVIEWED) {
            throw new BusinessException(
                    "Reviewed submissions cannot be updated");
        }

        if (request.getSubmissionUrl() == null
                || request.getSubmissionUrl().isBlank()) {
            throw new BusinessException("Submission URL cannot be blank");
        }

        assSMapper.updateEntity(request, submission);

        LocalDateTime now = LocalDateTime.now();

        submission.setSubmittedAt(now);

        // Güncelleme zamanına göre teslim durumunu yeniden hesapla.
        if (submission.getAssignment().getDeadline() != null
                && now.isAfter(submission.getAssignment().getDeadline())) {
            submission.setStudentStatus(StudentSubmissionStatus.LATE);
        } else {
            submission.setStudentStatus(StudentSubmissionStatus.SUBMITTED);
        }

        // Yeniden teslim edildiğinde değerlendirme beklemeye alınır.
        submission.setScore(null);
        submission.setFeedback(null);
        submission.setTeacherStatus(TeacherReviewStatus.PENDING);

        return assSMapper.toResponse(submission);
    }

    @Override
    @Transactional
    public AssignmentSubmissionResponse reviewSubmission(
            Long id,
            AssignmentSubmissionReviewRequest request) {

        AssignmentSubmission submission = assSRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Submission not found"));

        validateTeacherCourseAccess(
                submission.getAssignment().getCourse().getId()
        );

        if (submission.getStudentStatus() != StudentSubmissionStatus.SUBMITTED
                && submission.getStudentStatus() != StudentSubmissionStatus.LATE) {
            throw new BusinessException("Submission has not been submitted");
        }

        Integer score = request.getScore();
        Integer maxScore = submission.getAssignment().getMaxScore();

        if (score == null || score < 0) {
            throw new BusinessException("Score cannot be negative or null");
        }

        if (maxScore != null && score > maxScore) {
            throw new BusinessException(
                    "Score cannot be greater than maximum score");
        }

        submission.setScore(score);
        submission.setFeedback(request.getFeedback());
        submission.setTeacherStatus(TeacherReviewStatus.REVIEWED);

        return assSMapper.toResponse(submission);
    }

    // Authentication işlemleri

    private Authentication getAuthentication() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }

        return authentication;
    }

    private String getCurrentUserEmail() {
        return getAuthentication().getName();
    }

    private boolean hasAuthority(String authority) {
        return getAuthentication().getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(authority));
    }

    // Öğretmen veya admin erişim kontrolü

    private void validateTeacherCourseAccess(Long courseId) {

        if (hasAuthority("ADMIN")) {
            return;
        }

        boolean assigned = teacherAssignmentRepository
                .existsByCourse_IdAndTeacher_User_EmailAndStatus(
                        courseId,
                        getCurrentUserEmail(),
                        TeacherAssignmentStatus.ACTIVE
                );

        if (!assigned) {
            throw new AccessDeniedException(
                    "You are not assigned to this course");
        }
    }
}
