package com.example.security_demo.services.concrets;

import com.example.security_demo.core.exceptions.BusinessException;
import com.example.security_demo.core.exceptions.DuplicateResourceException;
import com.example.security_demo.core.exceptions.ResourceNotFoundException;
import com.example.security_demo.entities.Assignment;
import com.example.security_demo.entities.AssignmentSubmission;
import com.example.security_demo.entities.Enrollment;
import com.example.security_demo.entities.enums.AssignmentStatus;
import com.example.security_demo.entities.enums.EnrollmentStatus;
import com.example.security_demo.entities.enums.StudentSubmissionStatus;
import com.example.security_demo.entities.enums.TeacherReviewStatus;
import com.example.security_demo.repositories.AssignmentRepository;
import com.example.security_demo.repositories.AssignmentSubmissionRepository;
import com.example.security_demo.repositories.EnrollmentRepository;
import com.example.security_demo.services.abstracts.AssignmentSubmissionService;
import com.example.security_demo.services.dtos.requests.assignment_submission.AssignmentSubmissionCreateRequest;
import com.example.security_demo.services.dtos.requests.assignment_submission.AssignmentSubmissionReviewRequest;
import com.example.security_demo.services.dtos.requests.assignment_submission.AssignmentSubmissionUpdateRequest;
import com.example.security_demo.services.dtos.response.assignment_submission.AssignmentSubmissionResponse;
import com.example.security_demo.services.mappers.AssignmentSubmissionMapper;
import lombok.RequiredArgsConstructor;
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

    @Override
    @Transactional
    public AssignmentSubmissionResponse submitAssignment(
            Long assignmentId,
            AssignmentSubmissionCreateRequest request) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Assignment not found"));

        Enrollment enrollment = enrollmentRepository
                .findByStudent_User_EmailAndCourse_IdAndEnrollmentStatus(
                        email,
                        assignment.getCourse().getId(),
                        EnrollmentStatus.ACTIVE
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException("Active enrollment not found"));

        if (assignment.getAssignmentStatus() != AssignmentStatus.ACTIVE) {
            throw new BusinessException("Assignment is not active");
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

        //TODO: İleride kullanıcı isteklerine göre bu durum değişebilir.
        // Hocalar belki geç teslim ödevlerini de görmek isteyebilir.
        // O zaman yukarıdaki deadline kontrolü kaldırılabilir ve aşağıdaki
        // LATE / SUBMITTED ayrımı kullanılabilir.

        // LocalDateTime now = LocalDateTime.now();
        //
        // submission.setSubmittedAt(now);
        //
        // if (assignment.getDeadline() != null
        //         && now.isAfter(assignment.getDeadline())) {
        //     submission.setStudentStatus(StudentSubmissionStatus.LATE);
        // } else {
        //     submission.setStudentStatus(StudentSubmissionStatus.SUBMITTED);
        // }

        // O if kontrolü yerine bu da yazılabilir eğer statüsü LATE olan
        // ödevde görüntülenmek isteniyorsa.

        AssignmentSubmission submission = assSMapper.toEntity(request);

        submission.setEnrollment(enrollment);
        submission.setAssignment(assignment);
        submission.setSubmittedAt(LocalDateTime.now());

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
    public List<AssignmentSubmissionResponse> getMySubmissions() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        List<AssignmentSubmission> submissions =
                assSRepository.findAllByEnrollment_Student_User_Email(email);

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

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        AssignmentSubmission submission = assSRepository
                .findByIdAndEnrollment_Student_User_Email(id, email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Submission not found"));

        // Eğer süre geçtiyse yine de ödevi teslim alıp görüntülemek istiyorsak
        // bu sorguyu kaldırmalıyız.
        if (submission.getAssignment().getDeadline() != null
                && LocalDateTime.now().isAfter(
                submission.getAssignment().getDeadline())) {
            throw new BusinessException("Assignment deadline has passed");
        }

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

        if (request.getSubmissionUrl() == null
                || request.getSubmissionUrl().isBlank()) {
            throw new BusinessException("Submission URL cannot be blank");
        }

        assSMapper.updateEntity(request, submission);

        submission.setSubmittedAt(LocalDateTime.now());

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

        if (submission.getStudentStatus() != StudentSubmissionStatus.SUBMITTED
                && submission.getStudentStatus() != StudentSubmissionStatus.LATE) {
            throw new BusinessException("Submission has not been submitted");
        }

        Integer maxScore = submission.getAssignment().getMaxScore();

        if (maxScore != null && request.getScore() > maxScore) {
            throw new BusinessException(
                    "Score cannot be greater than maximum score");
        }

        submission.setScore(request.getScore());
        submission.setFeedback(request.getFeedback());
        submission.setTeacherStatus(TeacherReviewStatus.REVIEWED);

        return assSMapper.toResponse(submission);
    }
}
