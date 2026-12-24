package com.lms.controller;

import com.lms.dto.AssignmentSubmissionResponse;
import com.lms.dto.AttendanceRequest;
import com.lms.dto.AttendanceResponse;
import com.lms.dto.EnrollmentResponse;
import com.lms.dto.EvaluateSubmissionRequest;
import com.lms.dto.LiveClassResponse;
import com.lms.dto.NoteResponse;
import com.lms.dto.TeacherDashboardResponse;
import com.lms.entity.Batch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.multipart.MultipartFile;
 
import com.lms.service.TeacherService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teacher")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(
            TeacherService teacherService) {

        this.teacherService = teacherService;
    }

   

    @GetMapping("/batches")
    public ResponseEntity<List<Batch>> getMyBatches(
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                teacherService.getMyBatches(email)
        );
    }
    
    @GetMapping("/batches/{batchId}/students")
    public ResponseEntity<Page<EnrollmentResponse>> getBatchStudents(
            @PathVariable Long batchId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "id"));

        return ResponseEntity.ok(
                teacherService.getStudentsFromBatch(
                        authentication.getName(),
                        batchId,
                        pageable));
    }
    @GetMapping("/live-classes")
    public ResponseEntity<Page<LiveClassResponse>> getMyLiveClasses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        // Validate page number
        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        // Validate page size
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "id")
        );

        return ResponseEntity.ok(
                teacherService.getMyLiveClasses(
                        authentication.getName(), pageable)
        );
    }
    @GetMapping("/notes")
    public ResponseEntity<Page<NoteResponse>> getMyNotes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {

        // Validate page number
        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        // Validate page size
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "id")
        );

        return ResponseEntity.ok(
                teacherService.getMyNotes(
                        authentication.getName(), pageable)
        );
    }
    
    
    @GetMapping("/notes/{noteId}/download")
    public ResponseEntity<Map<String, String>> downloadNote(
            @PathVariable Long noteId,
            Authentication authentication) {

        String email = authentication.getName();

        String signedUrl =
                teacherService.downloadNote(email, noteId);

        return ResponseEntity.ok(
                Map.of("downloadUrl", signedUrl)
        );
    }
    @GetMapping("/assignment-submissions")
    public ResponseEntity<Page<AssignmentSubmissionResponse>>
            getMyAssignmentSubmissions(
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "10") int size,
                    Authentication authentication) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "id")
        );

        return ResponseEntity.ok(
                teacherService.getMyAssignmentSubmissions(
                        authentication.getName(), pageable)
        );
    }
    
    @PutMapping("/assignment-submissions/{submissionId}/evaluate")
    public ResponseEntity<AssignmentSubmissionResponse> evaluateSubmission(
            @PathVariable Long submissionId,
            @Valid @RequestBody EvaluateSubmissionRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        AssignmentSubmissionResponse response =
                teacherService.evaluateSubmission(
                        email,
                        submissionId,
                        request
                );

        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/attendance")
    public ResponseEntity<AttendanceResponse> markAttendance(
            @Valid @RequestBody AttendanceRequest request,
            Authentication authentication) {

        String email = authentication.getName();

        AttendanceResponse response =
                teacherService.markAttendance(email, request);

        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/attendance/batch/{batchId}")
    public ResponseEntity<List<AttendanceResponse>> getBatchAttendance(
            @PathVariable Long batchId,
            @RequestParam LocalDate date,
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                teacherService.getBatchAttendance(
                        email, batchId, date)
        );
    }
    @GetMapping("/dashboard")
    public ResponseEntity<TeacherDashboardResponse> getDashboard(
            Authentication authentication) {

        return ResponseEntity.ok(
                teacherService.getDashboard(
                        authentication.getName())
        );
    }
    
    @PostMapping(
            value = "/batches/{batchId}/notes",
            consumes = "multipart/form-data"
    )
    public ResponseEntity<NoteResponse> uploadNote(
            @PathVariable Long batchId,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam MultipartFile file,
            Authentication authentication) {

        NoteResponse response = teacherService.uploadNote(
                authentication.getName(),
                batchId,
                title,
                description,
                file
        );

        return ResponseEntity.ok(response);
    }
}