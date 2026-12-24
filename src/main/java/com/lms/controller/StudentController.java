package com.lms.controller;

 
import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.lms.dto.AssignmentResponse;
import com.lms.dto.AttendanceResponse;
import com.lms.dto.AttendanceSummaryResponse;
import com.lms.dto.EnrollmentResponse;
import com.lms.dto.LiveClassResponse;
import com.lms.dto.NoteResponse;
import com.lms.dto.StudentBatchResponse;
import com.lms.dto.StudentDashboardResponse;
import com.lms.service.StudentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    @Autowired
    private StudentService studentService;
    
    public StudentController(StudentService studentService) {
		// TODO Auto-generated constructor stub
    	this.studentService=studentService;
	}

    @GetMapping("/batches")
    public ResponseEntity<Page<EnrollmentResponse>> getMyBatches(
            Authentication authentication,
            Pageable pageable) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                studentService.getMyBatches(email, pageable)
        );
    }
    
    
    @GetMapping("/batches/{batchId}")
    public ResponseEntity<StudentBatchResponse> getBatchDetails(
            @PathVariable Long batchId,
            Authentication authentication) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                studentService.getBatchDetails(
                        email,
                        batchId
                )
        );
    }
    
    
    
    @GetMapping("/live-classes")
    public ResponseEntity<Page<LiveClassResponse>> getMyLiveClasses(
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
                studentService.getMyLiveClasses(
                        authentication.getName(), pageable)
        );
    }
    
    
    @GetMapping("/notes")
    public ResponseEntity<Page<NoteResponse>> getMyNotes(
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
        
        String email = authentication.getName();

        return ResponseEntity.ok(
                studentService.getMyNotes(
                        authentication.getName(), pageable)
        );
    }
    
    
    
    @GetMapping("/notes/{noteId}/download")
    public ResponseEntity<Map<String, String>> downloadNote(
            @PathVariable Long noteId,
            Authentication authentication) {

        String email = authentication.getName();

        String signedUrl =
                studentService.downloadNote(
                        email,
                        noteId
                );

        return ResponseEntity.ok(
                Map.of("downloadUrl", signedUrl)
        );
    }
    @GetMapping("/assignments")
    public ResponseEntity<Page<AssignmentResponse>> getMyAssignments(
            Authentication authentication,
            Pageable pageable) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                studentService.getMyAssignments(email, pageable)
        );
    }
    
    
    
    
    @PostMapping(
            value = "/assignments/{assignmentId}/submit",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<Map<String, String>> submitAssignment(
            @PathVariable Long assignmentId,
            @RequestPart("file") MultipartFile file,
            Authentication authentication)
            throws IOException {

        String email = authentication.getName();

        String message =
                studentService.submitAssignment(
                        email,
                        assignmentId,
                        file
                );

        return ResponseEntity.ok(
                Map.of("message", message)
        );
    }
    
    @GetMapping("/attendance")
    public ResponseEntity<Page<AttendanceResponse>> getMyAttendance(
            Authentication authentication,
            Pageable pageable) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                studentService.getMyAttendance(email, pageable)
        );
    }
    @GetMapping("/attendance/summary")
    public ResponseEntity<AttendanceSummaryResponse>
            getMyAttendanceSummary(
                    Authentication authentication) {

        return ResponseEntity.ok(
                studentService.getMyAttendanceSummary(
                        authentication.getName()
                )
        );
    }
    
    @GetMapping("/dashboard")
    public ResponseEntity<StudentDashboardResponse> getDashboard(
            Authentication authentication) {

        return ResponseEntity.ok(
                studentService.getDashboard(
                        authentication.getName()));
    }
    
}
	

