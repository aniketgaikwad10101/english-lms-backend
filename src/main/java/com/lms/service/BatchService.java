package com.lms.service;

import com.lms.dto.BatchRequest;
import com.lms.entity.Batch;
import com.lms.entity.Course;
import com.lms.entity.Enrollment;
import com.lms.entity.EnrollmentStatus;
import com.lms.entity.User;

import com.lms.repository.BatchRepository;
import com.lms.repository.CourseRepository;
import com.lms.repository.EnrollmentRepository;
import com.lms.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BatchService {

    private final BatchRepository batchRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final EnrollmentRepository enrollmentRepository;

    public BatchService(
            BatchRepository batchRepository,
            CourseRepository courseRepository,
            UserRepository userRepository,
            NotificationService notificationService,
            EnrollmentRepository enrollmentRepository) {

        this.batchRepository = batchRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.enrollmentRepository=enrollmentRepository;
    }

    public Batch createBatch(BatchRequest request) {

        Course course = courseRepository
                .findById(request.getCourseId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Course not found"
                        )
                );

        Batch batch = new Batch();

        batch.setName(request.getName());
        batch.setCourse(course);
        batch.setStartDate(request.getStartDate());
        batch.setEndDate(request.getEndDate());
        batch.setStartTime(request.getStartTime());
        batch.setEndTime(request.getEndTime());

        // Teacher optional during batch creation
        if (request.getTeacherId() != null) {

            User teacher = userRepository
                    .findById(request.getTeacherId())
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "Teacher not found"
                            )
                    );

            if (!"TEACHER".equals(teacher.getRole())) {

                throw new RuntimeException(
                        "Selected user is not a teacher"
                );
            }

            batch.setTeacher(teacher);
        }

        Batch savedBatch = batchRepository.save(batch);

     // Notify the assigned teacher
     User teacher = savedBatch.getTeacher();

     if (teacher != null) {
         notificationService.createNotification(
                 teacher.getEmail(),
                 "New Batch Assigned",
                 "You have been assigned to the new batch: "
                         + savedBatch.getName(),
                 "BATCH"
         );
     }

     return savedBatch;
    }


public Page<Batch> getAllBatches(Pageable pageable) {

    return batchRepository.findAll(pageable);

}


    public Batch getBatchById(Long id) {

        return batchRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Batch not found"
                        )
                );
    }
//    batch update
    public Batch updateBatch(Long id, BatchRequest request) {

        Batch batch = batchRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Batch not found")
                );

        Course course = courseRepository
                .findById(request.getCourseId())
                .orElseThrow(() ->
                        new RuntimeException("Course not found")
                );
        User previousTeacher = batch.getTeacher();
        batch.setName(request.getName());
        batch.setCourse(course);
        batch.setStartDate(request.getStartDate());
        batch.setEndDate(request.getEndDate());
        batch.setStartTime(request.getStartTime());
        batch.setEndTime(request.getEndTime());

        // Update teacher
        if (request.getTeacherId() != null) {

            User teacher = userRepository
                    .findById(request.getTeacherId())
                    .orElseThrow(() ->
                            new RuntimeException("Teacher not found")
                    );

            if (!"TEACHER".equals(teacher.getRole())) {

                throw new RuntimeException(
                        "Selected user is not a teacher"
                );
            }

            batch.setTeacher(teacher);

        } else {

            batch.setTeacher(null);
        }

        Batch updatedBatch = batchRepository.save(batch);

        User currentTeacher = updatedBatch.getTeacher();

        // Notify the previous teacher if removed or reassigned
        if (previousTeacher != null &&
                (currentTeacher == null ||
                 !previousTeacher.getId().equals(currentTeacher.getId()))) {

            notificationService.createNotification(
                    previousTeacher.getEmail(),
                    "Batch Assignment Updated",
                    "You are no longer assigned to batch: "
                            + updatedBatch.getName(),
                    "BATCH_UPDATED"
            );
        }

        // Notify the current teacher if newly assigned or reassigned
        if (currentTeacher != null &&
                (previousTeacher == null ||
                 !currentTeacher.getId().equals(previousTeacher.getId()))) {

            notificationService.createNotification(
                    currentTeacher.getEmail(),
                    "New Batch Assignment",
                    "You have been assigned to batch: "
                            + updatedBatch.getName(),
                    "BATCH_UPDATED"
            );
        }

        return updatedBatch;
    }
//    batch delete

public void deleteBatch(Long id) {

    // 1. Find the batch
    Batch batch = batchRepository.findById(id)
            .orElseThrow(() ->
                    new RuntimeException(
                            "Batch not found with id: " + id
                    )
            );

    // 2. Notify the assigned teacher
    User teacher = batch.getTeacher();

    if (teacher != null) {
        notificationService.createNotification(
                teacher.getEmail(),
                "Batch Cancelled",
                "The batch '" + batch.getName()
                        + "' assigned to you has been deleted.",
                "BATCH_DELETED"
        );
    }

    // 3. Notify active students in the batch
    List<Enrollment> enrollments =
            enrollmentRepository.findByBatchIdAndStatus(
                    batch.getId(),
                    EnrollmentStatus.ACTIVE
            );

    for (Enrollment enrollment : enrollments) {
        notificationService.createNotification(
                enrollment.getStudent().getEmail(),
                "Batch Cancelled",
                "The batch '" + batch.getName()
                        + "' has been cancelled.",
                "BATCH_DELETED"
        );
    }

    // 4. Delete the batch
    batchRepository.delete(batch);
}

}