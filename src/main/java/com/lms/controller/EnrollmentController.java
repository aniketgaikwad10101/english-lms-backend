package com.lms.controller;

import com.lms.dto.EnrollmentRequest;
import com.lms.entity.Enrollment;
import com.lms.service.EnrollmentService;
import com.lms.entity.EnrollmentStatus;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(
            EnrollmentService enrollmentService) {

        this.enrollmentService = enrollmentService;
    }

    // ENROLL STUDENT
    @PostMapping
    public ResponseEntity<Enrollment> enrollStudent(
            @Valid @RequestBody EnrollmentRequest request) {

        Enrollment enrollment =
                enrollmentService.enrollStudent(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(enrollment);
    }

    // GET ALL ENROLLMENTS
    @GetMapping("/enrollments")
    public ResponseEntity<Page<Enrollment>> getAllEnrollments(
            Pageable pageable) {

        return ResponseEntity.ok(
                enrollmentService.getAllEnrollments(pageable)
        );
    }

    // GET STUDENTS OF BATCH
    @GetMapping("/batch/{batchId}")
    public ResponseEntity<List<Enrollment>>
    getStudentsByBatch(
            @PathVariable Long batchId) {

        return ResponseEntity.ok(
                enrollmentService
                        .getStudentsByBatch(batchId)
        );
    }

    // GET BATCHES OF STUDENT
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Enrollment>>
    getBatchesByStudent(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                enrollmentService
                        .getBatchesByStudent(studentId)
        );
    }
    

    // UPDATE ENROLLMENT STATUS
    @PatchMapping("/{enrollmentId}/status")
    public ResponseEntity<Enrollment> updateEnrollmentStatus(
            @PathVariable Long enrollmentId,
            @RequestParam EnrollmentStatus status) {

        Enrollment updatedEnrollment =
                enrollmentService.updateEnrollmentStatus(
                        enrollmentId, status);

        return ResponseEntity.ok(updatedEnrollment);
    }
    

    // DELETE ENROLLMENT
    @DeleteMapping("/{enrollmentId}")
    public ResponseEntity<String> deleteEnrollment(
            @PathVariable Long enrollmentId) {

        enrollmentService.deleteEnrollment(enrollmentId);

        return ResponseEntity.ok(
                "Enrollment deleted successfully"
        );
    }


}