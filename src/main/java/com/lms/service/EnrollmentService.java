package com.lms.service;

import com.lms.dto.EnrollmentRequest;
import com.lms.entity.Batch;
import com.lms.entity.Enrollment;
import com.lms.entity.EnrollmentStatus;
import com.lms.entity.User;

import com.lms.repository.BatchRepository;
import com.lms.repository.EnrollmentRepository;
import com.lms.repository.UserRepository;
import com.lms.service.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final BatchRepository batchRepository;
    private final NotificationService notificationService;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            UserRepository userRepository,
            BatchRepository batchRepository,
            NotificationService notificationService) {

        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.batchRepository = batchRepository;
        this.notificationService = notificationService;
    }

    // CREATE ENROLLMENT
    public Enrollment enrollStudent(
            EnrollmentRequest request) {

        // 1. Find student
        User student = userRepository
                .findById(request.getStudentId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Student not found"
                        )
                );

        // 2. Check role
        if (!"STUDENT".equals(student.getRole())) {

            throw new RuntimeException(
                    "Selected user is not a student"
            );
        }

        // 3. Find batch
        Batch batch = batchRepository
                .findById(request.getBatchId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Batch not found"
                        )
                );

        // 4. Check duplicate enrollment
        boolean alreadyEnrolled =
                enrollmentRepository
                        .existsByStudentIdAndBatchId(
                                request.getStudentId(),
                                request.getBatchId()
                        );

        if (alreadyEnrolled) {

            throw new RuntimeException(
                    "Student is already enrolled in this batch"
            );
        }

        // 5. Create enrollment
        Enrollment enrollment = new Enrollment();

        enrollment.setStudent(student);
        enrollment.setBatch(batch);
        enrollment.setEnrollmentDate(
                LocalDate.now()
        );
        enrollment.setStatus(
                EnrollmentStatus.ACTIVE
        );


Enrollment savedEnrollment =
        enrollmentRepository.save(enrollment);

// Notify the student
notificationService.createNotification(
        student.getEmail(),
        "Enrollment Successful",
        "You have successfully enrolled in batch: "
                + batch.getName(),
        "ENROLLMENT"
);

// Notify the assigned teacher
User teacher = batch.getTeacher();

if (teacher != null) {
    notificationService.createNotification(
            teacher.getEmail(),
            "New Student Enrolled",
            student.getName()
                    + " has enrolled in your batch: "
                    + batch.getName(),
            "ENROLLMENT"
    );
}

return savedEnrollment;

    }

    // GET ALL ENROLLMENTS
 // GET ALL ENROLLMENTS WITH PAGINATION
    public Page<Enrollment> getAllEnrollments(Pageable pageable) {

        return enrollmentRepository.findAll(pageable);

    }

    // GET STUDENTS OF A BATCH
    public List<Enrollment> getStudentsByBatch(
            Long batchId) {

        if (!batchRepository.existsById(batchId)) {

            throw new RuntimeException(
                    "Batch not found"
            );
        }

        return enrollmentRepository
                .findByBatchId(batchId);
    }

    // GET BATCHES OF A STUDENT
    public List<Enrollment> getBatchesByStudent(
            Long studentId) {

        if (!userRepository.existsById(studentId)) {

            throw new RuntimeException(
                    "Student not found"
            );
        }

        return enrollmentRepository
                .findByStudentId(studentId);
    }
    

    // UPDATE ENROLLMENT STATUS
    public Enrollment updateEnrollmentStatus(
            Long enrollmentId,
            EnrollmentStatus newStatus) {

        // 1. Find enrollment
        Enrollment enrollment = enrollmentRepository
                .findById(enrollmentId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Enrollment not found"
                        )
                );

        // 2. Check whether status has changed
        EnrollmentStatus oldStatus = enrollment.getStatus();

        if (oldStatus == newStatus) {
            return enrollment;
        }

        // 3. Update status
        enrollment.setStatus(newStatus);

        Enrollment updatedEnrollment =
                enrollmentRepository.save(enrollment);

        // 4. Get student and batch
        User student = updatedEnrollment.getStudent();
        Batch batch = updatedEnrollment.getBatch();

        // 5. Notify the student
        notificationService.createNotification(
                student.getEmail(),
                "Enrollment Status Updated",
                "Your enrollment status for batch "
                        + batch.getName()
                        + " has changed to "
                        + newStatus,
                "ENROLLMENT_UPDATED"
        );

        return updatedEnrollment;
    }
    

    // DELETE ENROLLMENT
    public void deleteEnrollment(Long enrollmentId) {

        // 1. Find enrollment
        Enrollment enrollment = enrollmentRepository
                .findById(enrollmentId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Enrollment not found"
                        )
                );

        // 2. Get student and batch details before deletion
        User student = enrollment.getStudent();
        Batch batch = enrollment.getBatch();

        // 3. Notify student
        notificationService.createNotification(
                student.getEmail(),
                "Enrollment Cancelled",
                "Your enrollment in batch '"
                        + batch.getName()
                        + "' has been cancelled.",
                "ENROLLMENT_DELETED"
        );

        // 4. Delete enrollment
        enrollmentRepository.delete(enrollment);
    }


}