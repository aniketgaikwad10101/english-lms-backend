package com.lms.service;

import com.lms.dto.AssignmentRequest;
import com.lms.dto.AssignmentResponse;
import com.lms.dto.TeacherRequest;
import com.lms.entity.Assignment;
import com.lms.entity.Batch;
import com.lms.entity.User;
import com.lms.repository.AssignmentRepository;
import com.lms.repository.AssignmentSubmissionRepository;
import com.lms.repository.BatchRepository;
import com.lms.repository.UserRepository;
import com.lms.entity.Enrollment;
import com.lms.entity.EnrollmentStatus;
import com.lms.repository.EnrollmentRepository;
import com.lms.exception.BusinessException;
import com.lms.exception.ResourceNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
 

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final BatchRepository batchRepository;
    private final AssignmentRepository assignmentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final NotificationService notificationService;
    private final AssignmentSubmissionRepository assignmentSubmissionRepository;

    public AdminService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            BatchRepository batchRepository,
            AssignmentRepository assignmentRepository,
            EnrollmentRepository enrollmentRepository,
            NotificationService notificationService,
            AssignmentSubmissionRepository assignmentSubmissionRepository) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.batchRepository = batchRepository;
        this.assignmentRepository = assignmentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.notificationService = notificationService;
        this.assignmentSubmissionRepository=assignmentSubmissionRepository;
    }

    public User createTeacher(TeacherRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {

            throw new RuntimeException(
                    "Email already registered"
            );
        }

        User teacher = new User();

        teacher.setName(request.getName());
        teacher.setEmail(request.getEmail());

        teacher.setPassword(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );

        teacher.setPhone(request.getPhone());

        // Important
        teacher.setRole("TEACHER");

        return userRepository.save(teacher);
    }

    
public AssignmentResponse createAssignment(
        AssignmentRequest request,
        String email) {

    // 1. Find logged-in admin
    User admin = userRepository.findByEmail(email)
            .orElseThrow(() ->
                    new RuntimeException("Admin not found"));

    // 2. Check admin role
    if (!"ADMIN".equals(admin.getRole())) {
        throw new RuntimeException(
                "Only admin can create assignment");
    }

    // 3. Find batch
    Batch batch = batchRepository.findById(request.getBatchId())
            .orElseThrow(() ->
                    new RuntimeException("Batch not found"));

    // 4. Create assignment
    Assignment assignment = new Assignment();

    assignment.setTitle(request.getTitle());
    assignment.setDescription(request.getDescription());
    assignment.setDeadline(request.getDeadline());
    assignment.setBatch(batch);
    assignment.setCreatedBy(admin);
    assignment.setCreatedAt(LocalDateTime.now());

    // 5. Save assignment
    Assignment savedAssignment =
            assignmentRepository.save(assignment);

    // 6. Find active students in the batch
    List<Enrollment> enrollments =
            enrollmentRepository.findByBatchIdAndStatus(
                    batch.getId(),
                    EnrollmentStatus.ACTIVE);

    // 7. Notify every active student
    for (Enrollment enrollment : enrollments) {

        notificationService.createNotification(
                enrollment.getStudent().getEmail(),
                "New Assignment",
                "A new assignment '"
                        + savedAssignment.getTitle()
                        + "' has been created for your batch."
                        + " Deadline: "
                        + savedAssignment.getDeadline(),
                "ASSIGNMENT"
        );
    }
 // Notify the assigned teacher
    User teacher = batch.getTeacher();

    if (teacher != null) {
        notificationService.createNotification(
            teacher.getEmail(),
            "New Assignment Created",
            "A new assignment '" + savedAssignment.getTitle()
                + "' has been created for your batch. Deadline: "
                + savedAssignment.getDeadline(),
            "ASSIGNMENT"
        );
    }
    
    

    // 8. Return the existing response
    return convertToAssignmentResponse(savedAssignment);
}

//## update an assingment

public AssignmentResponse updateAssignment(
        Long id,
        AssignmentRequest request,
        String email) {

    // 1. Find logged-in admin
    User admin = userRepository.findByEmail(email)
            .orElseThrow(() ->
                    new RuntimeException("Admin not found"));

    // 2. Check admin role
    if (!"ADMIN".equals(admin.getRole())) {
        throw new RuntimeException(
                "Only admin can update assignment");
    }

    // 3. Find existing assignment
    Assignment assignment = assignmentRepository.findById(id)
            .orElseThrow(() ->
                    new RuntimeException("Assignment not found"));

    // 4. Find batch
    Batch batch = batchRepository.findById(request.getBatchId())
            .orElseThrow(() ->
                    new RuntimeException("Batch not found"));

    // 5. Update assignment details
    assignment.setTitle(request.getTitle());
    assignment.setDescription(request.getDescription());
    assignment.setDeadline(request.getDeadline());
    assignment.setBatch(batch);

    // 6. Save updated assignment
    Assignment updatedAssignment =
            assignmentRepository.save(assignment);

    // 7. Notify active students in the batch
    List<Enrollment> enrollments =
            enrollmentRepository.findByBatchIdAndStatus(
                    batch.getId(),
                    EnrollmentStatus.ACTIVE);

    for (Enrollment enrollment : enrollments) {
        notificationService.createNotification(
                enrollment.getStudent().getEmail(),
                "Assignment Updated",
                "The assignment '"
                        + updatedAssignment.getTitle()
                        + "' has been updated. New deadline: "
                        + updatedAssignment.getDeadline(),
                "ASSIGNMENT_UPDATED"
        );
    }

    // 8. Notify the assigned teacher
    User teacher = batch.getTeacher();

    if (teacher != null) {
        notificationService.createNotification(
                teacher.getEmail(),
                "Assignment Updated",
                "The assignment '"
                        + updatedAssignment.getTitle()
                        + "' has been updated for your batch: "
                        + batch.getName()
                        + ". New deadline: "
                        + updatedAssignment.getDeadline(),
                "ASSIGNMENT_UPDATED"
        );
    }

    // 9. Return existing response format
    return convertToAssignmentResponse(updatedAssignment);
}

//## delete an assignment
@Transactional
public void deleteAssignment(Long id, String email) {

    // 1. Find logged-in admin
    User admin = userRepository.findByEmail(email)
            .orElseThrow(() ->
                    new RuntimeException("Admin not found"));

    // 2. Check admin role
    if (!"ADMIN".equals(admin.getRole())) {
        throw new RuntimeException(
                "Only admin can delete assignment");
    }

    // 3. Find assignment
    Assignment assignment = assignmentRepository.findById(id)
            .orElseThrow(() ->
                    new RuntimeException("Assignment not found"));

    // 4. Save details before deleting
    String title = assignment.getTitle();
    Batch batch = assignment.getBatch();

    // 5. Notify active students
    List<Enrollment> enrollments =
            enrollmentRepository.findByBatchIdAndStatus(
                    batch.getId(),
                    EnrollmentStatus.ACTIVE);

    for (Enrollment enrollment : enrollments) {
        notificationService.createNotification(
                enrollment.getStudent().getEmail(),
                "Assignment Cancelled",
                "The assignment '" + title
                        + "' has been cancelled for your batch: "
                        + batch.getName(),
                "ASSIGNMENT_DELETED"
        );
    }

    // 6. Notify assigned teacher
    User teacher = batch.getTeacher();

    if (teacher != null) {
        notificationService.createNotification(
                teacher.getEmail(),
                "Assignment Cancelled",
                "The assignment '" + title
                        + "' has been deleted from your batch: "
                        + batch.getName(),
                "ASSIGNMENT_DELETED"
        );
    }
    // 1. First delete all child submissions
    assignmentSubmissionRepository.deleteByAssignmentId(assignment.getId());

    // 2. Now delete the parent assignment
    
    // 7. Delete assignment
    assignmentRepository.delete(assignment);
}



    private AssignmentResponse convertToAssignmentResponse(
            Assignment assignment) {

        Batch batch = assignment.getBatch();
        User user = assignment.getCreatedBy();

        return new AssignmentResponse(
                assignment.getId(),
                assignment.getTitle(),
                assignment.getDescription(),
                assignment.getDeadline(),
                batch.getId(),
                batch.getName(),
                user.getId(),
                assignment.getCreatedAt()
        );
    }

@Transactional
public User assignUserRole(String email, String role) {

    if (email == null || email.isBlank()) {
        throw new BusinessException("Email is required");
    }

    if (role == null || role.isBlank()) {
        throw new BusinessException("Role is required");
    }

    String normalizedEmail = email.trim()
            .toLowerCase(java.util.Locale.ROOT);

    String normalizedRole = role.trim()
            .toUpperCase(java.util.Locale.ROOT);

    if (normalizedRole.startsWith("ROLE_")) {
        normalizedRole = normalizedRole.substring(5);
    }

    if (!normalizedRole.equals("STUDENT")
            && !normalizedRole.equals("TEACHER")) {
        throw new BusinessException(
                "Role must be STUDENT or TEACHER"
        );
    }

    User user = userRepository.findByEmail(normalizedEmail)
            .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "User not found with email: " + normalizedEmail
                    )
            );

    user.setRole(normalizedRole);

    return userRepository.save(user);
}

}