package com.lms.service;

import com.lms.dto.LiveClassRequest;
import com.lms.dto.LiveClassResponse;
import com.lms.entity.Batch;
import com.lms.entity.LiveClass;
import com.lms.repository.BatchRepository;
import com.lms.repository.LiveClassRepository;
import com.lms.entity.Enrollment;
import com.lms.entity.EnrollmentStatus;
import com.lms.repository.EnrollmentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

import org.springframework.stereotype.Service;



@Service
public class LiveClassService {

    private final LiveClassRepository liveClassRepository;
    private final BatchRepository batchRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final NotificationService notificationService;

    public LiveClassService(
            LiveClassRepository liveClassRepository,
            BatchRepository batchRepository,
            EnrollmentRepository enrollmentRepository,
            NotificationService notificationService) {

        this.liveClassRepository = liveClassRepository;
        this.batchRepository = batchRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.notificationService = notificationService;
    }

    // CREATE LIVE CLASS
    public LiveClassResponse createLiveClass(
            LiveClassRequest request) {

        // Find batch
        Batch batch = batchRepository
                .findById(request.getBatchId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Batch not found"
                        )
                );

        // Create LiveClass
        LiveClass liveClass = new LiveClass();

        liveClass.setTitle(request.getTitle());
        liveClass.setBatch(batch);
        liveClass.setDate(request.getDate());
        liveClass.setStartTime(request.getStartTime());
        liveClass.setEndTime(request.getEndTime());
        liveClass.setMeetingLink(
                request.getMeetingLink()
        );

        LiveClass saved =
                liveClassRepository.save(liveClass);
         

        List<Enrollment> enrollments =
                enrollmentRepository.findByBatchIdAndStatus(
                        saved.getBatch().getId(),
                        EnrollmentStatus.ACTIVE
                );

        for (Enrollment enrollment : enrollments) {
            notificationService.createNotification(
                    enrollment.getStudent().getEmail(),
                    "New Live Class",
                    "A new live class '" + saved.getTitle()
                            + "' has been scheduled for "
                            + saved.getDate()
                            + " at " + saved.getStartTime() + ".",
                    "LIVE_CLASS"
            );
        }

        return convertToResponse(saved);

         
    }

    // CONVERT ENTITY → DTO
    private LiveClassResponse convertToResponse(
            LiveClass liveClass) {

        Batch batch = liveClass.getBatch();

        return new LiveClassResponse(

                liveClass.getId(),

                liveClass.getTitle(),

                batch.getId(),

                batch.getName(),

                liveClass.getDate(),

                liveClass.getStartTime(),

                liveClass.getEndTime(),

                liveClass.getMeetingLink()
        );
    }

    // GET ALL CLASSES OF BATCH
    public Page<LiveClassResponse> getClassesByBatch(
            Long batchId,
            Pageable pageable) {

        if (!batchRepository.existsById(batchId)) {
            throw new RuntimeException("Batch not found");
        }

        return liveClassRepository
                .findByBatchId(batchId, pageable)
                .map(this::convertToResponse);
    }
    

public LiveClassResponse updateLiveClass(
        Long id,
        LiveClassRequest request) {

    // 1. Find existing live class
    LiveClass liveClass = liveClassRepository
            .findById(id)
            .orElseThrow(() ->
                    new RuntimeException("Live class not found"));

    // 2. Find the batch
    Batch batch = batchRepository
            .findById(request.getBatchId())
            .orElseThrow(() ->
                    new RuntimeException("Batch not found"));

    // 3. Update live class details
    liveClass.setTitle(request.getTitle());
    liveClass.setBatch(batch);
    liveClass.setDate(request.getDate());
    liveClass.setStartTime(request.getStartTime());
    liveClass.setEndTime(request.getEndTime());
    liveClass.setMeetingLink(request.getMeetingLink());

    // 4. Save updated live class
    LiveClass updated =
            liveClassRepository.save(liveClass);

    // 5. Find active students in the updated batch
    List<Enrollment> enrollments =
            enrollmentRepository.findByBatchIdAndStatus(
                    updated.getBatch().getId(),
                    EnrollmentStatus.ACTIVE);

    // 6. Notify each active student
    for (Enrollment enrollment : enrollments) {

        notificationService.createNotification(
                enrollment.getStudent().getEmail(),
                "Live Class Updated",
                "The live class '" + updated.getTitle()
                        + "' has been updated. Date: "
                        + updated.getDate()
                        + ", Start time: "
                        + updated.getStartTime()
                        + ". Please check the latest details.",
                "LIVE_CLASS_UPDATED"
        );
    }

    // 7. Return existing response
    return convertToResponse(updated);
}

    

public void deleteLiveClass(Long id) {

    // 1. Find the live class before deleting it
    LiveClass liveClass = liveClassRepository
            .findById(id)
            .orElseThrow(() ->
                    new RuntimeException("Live class not found"));

    // 2. Store class details before deletion
    Long batchId = liveClass.getBatch().getId();
    String title = liveClass.getTitle();

    // 3. Find active students in this batch
    List<Enrollment> enrollments =
            enrollmentRepository.findByBatchIdAndStatus(
                    batchId,
                    EnrollmentStatus.ACTIVE);

    // 4. Notify students before deleting the class
    for (Enrollment enrollment : enrollments) {

        notificationService.createNotification(
                enrollment.getStudent().getEmail(),
                "Live Class Cancelled",
                "The live class '" + title
                        + "' has been cancelled.",
                "LIVE_CLASS_DELETED"
        );
    }

    // 5. Delete the live class
    liveClassRepository.delete(liveClass);
}

    
     
}