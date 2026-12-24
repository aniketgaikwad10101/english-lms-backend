package com.lms.service;

import java.time.LocalDateTime;
import java.util.List;

 
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.lms.dto.AssignmentResponse;
import com.lms.dto.AttendanceResponse;
import com.lms.dto.AttendanceSummaryResponse;
import com.lms.dto.EnrollmentResponse;
import com.lms.dto.LiveClassResponse;
import com.lms.dto.NoteResponse;
import com.lms.dto.StudentBatchResponse;
import com.lms.dto.StudentDashboardResponse;
import com.lms.entity.Assignment;
import com.lms.entity.AssignmentSubmission;
import com.lms.entity.Attendance;
import com.lms.entity.AttendanceStatus;
import com.lms.entity.Batch;
import com.lms.entity.Course;
import com.lms.entity.Enrollment;
import com.lms.entity.EnrollmentStatus;
import com.lms.entity.LiveClass;
import com.lms.entity.Note;
import com.lms.entity.User;
import com.lms.exception.BusinessException;
import com.lms.exception.ResourceNotFoundException;
import com.lms.repository.AssignmentRepository;
import com.lms.repository.AssignmentSubmissionRepository;
import com.lms.repository.AttendanceRepository;
import com.lms.repository.EnrollmentRepository;
import com.lms.repository.LiveClassRepository;
import com.lms.repository.NoteRepository;
import com.lms.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import io.jsonwebtoken.io.IOException;

@Service
public class StudentService {

   
    private UserRepository userRepository;
    private EnrollmentRepository enrollmentRepository; 
    private LiveClassRepository liveClassRepository;
    private NoteRepository noteRepository;
    private AssignmentRepository assignmentRepository;
    private AssignmentSubmissionRepository assignmentSubmissionRepository;
    private AttendanceRepository attendanceRepository;
    private SupabaseStorageService supabaseStorageService;
    private final NotificationService notificationService;
    
    
    

    public StudentService(UserRepository userRepository, EnrollmentRepository enrollmentRepository,
			LiveClassRepository liveClassRepository,NoteRepository noteRepository,
			AssignmentRepository assignmentRepository,
			AssignmentSubmissionRepository assignmentSubmissionRepository,
			AttendanceRepository attendanceRepository,			 
			SupabaseStorageService supabaseStorageService,
			 NotificationService notificationService) {
		
		this.userRepository = userRepository;
		this.enrollmentRepository = enrollmentRepository;
		this.liveClassRepository = liveClassRepository;
		this.noteRepository=noteRepository;
		this.assignmentRepository=assignmentRepository;
		this.attendanceRepository=attendanceRepository;
		this.assignmentSubmissionRepository=assignmentSubmissionRepository;	 
		this.supabaseStorageService=supabaseStorageService;
		this.notificationService = notificationService;
	}


public Page<EnrollmentResponse> getMyBatches(
        String email, Pageable pageable) {

    // 1. Find logged-in student
    User student = userRepository
            .findByEmail(email)
            .orElseThrow(() ->
                    new ResourceNotFoundException("Student not found"));

    // 2. Check role
    if (!"STUDENT".equals(student.getRole())) {
        throw new BusinessException("User is not a student");
    }

    // 3. Get student's enrollments with pagination
    Page<Enrollment> enrollmentPage =
            enrollmentRepository.findByStudentId(
                    student.getId(), pageable);

    // 4. Convert Entity into Response DTO
    return enrollmentPage.map(enrollment -> {

        Batch batch = enrollment.getBatch();

        return new EnrollmentResponse(

                enrollment.getId(),
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getPhone(),
                batch.getId(),
                batch.getName(),
                enrollment.getEnrollmentDate(),
                enrollment.getStatus().name()

        );
    });
}

    
    public StudentBatchResponse getBatchDetails(
            String email,
            Long batchId) {

        // 1. Find logged-in student
        User student = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new  ResourceNotFoundException("Student not found"));

        // 2. Check role
        if (!"STUDENT".equals(student.getRole())) {
            throw new  BusinessException("User is not a student");
        }

        // 3. Check whether student is enrolled in this batch
        Enrollment enrollment = enrollmentRepository
                .findByStudentIdAndBatchId(
                        student.getId(),
                        batchId
                )
                .orElseThrow(() ->
                        new BusinessException(
                                "You are not enrolled in this batch"
                        ));

        // 4. Get batch
        Batch batch = enrollment.getBatch();

        // 5. Get course
        Course course = batch.getCourse();

        // 6. Get teacher
        User teacher = batch.getTeacher();

        // 7. Convert Entity → DTO
        return new StudentBatchResponse(

                batch.getId(),
                batch.getName(),

                course.getId(),
                course.getName(),
                course.getDescription(),

                teacher != null ? teacher.getId() : null,
                teacher != null ? teacher.getName() : null,

                batch.getStartDate(),
                batch.getEndDate(),

                batch.getStartTime(),
                batch.getEndTime(),

                enrollment.getStatus().name()
        );
    }
    
    public Page<LiveClassResponse> getMyLiveClasses(
            String email, Pageable pageable) {

        // 1. Find logged-in student
        User student = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found"));

        // 2. Check role
        if (!"STUDENT".equals(student.getRole())) {
            throw new BusinessException("User is not a student");
        }

        // 3. Get student's enrollments
        List<Enrollment> enrollments =
                enrollmentRepository.findByStudentId(student.getId());

        // 4. Get batch IDs
        List<Long> batchIds = enrollments.stream()
                .map(enrollment -> enrollment.getBatch().getId())
                .toList();

        // 5. No enrolled batches
        if (batchIds.isEmpty()) {
            return Page.empty(pageable);
        }

        // 6. Get paginated live classes
        Page<LiveClass> liveClasses =
                liveClassRepository.findByBatchIdIn(batchIds, pageable);

        // 7. Convert to response
        return liveClasses.map(this::convertToLiveClassResponse);
    }
    
    private LiveClassResponse convertToLiveClassResponse(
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
    
//    ## get note
    
    public Page<NoteResponse> getMyNotes(
            String email, Pageable pageable) {

        // 1. Find logged-in student
        User student = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found"));

        // 2. Check role
        if (!"STUDENT".equals(student.getRole())) {
            throw new BusinessException("User is not a student");
        }

        // 3. Get student's enrollments
        List<Enrollment> enrollments =
                enrollmentRepository.findByStudentId(student.getId());

        // 4. Get batch IDs
        List<Long> batchIds = enrollments.stream()
                .map(enrollment -> enrollment.getBatch().getId())
                .toList();

        // 5. Student has no batches
        if (batchIds.isEmpty()) {
            return Page.empty(pageable);
        }

        // 6. Get paginated notes
        Page<Note> notes =
                noteRepository.findByBatchIdIn(batchIds, pageable);

        // 7. Convert to response
        return notes.map(this::convertToNoteResponse);
    }
    
    private NoteResponse convertToNoteResponse(Note note) {

        Batch batch = note.getBatch();
        User uploadedBy = note.getUploadedBy();

        return new NoteResponse(
                note.getId(),
                note.getTitle(),
                note.getDescription(),
                note.getFileName(),
                batch.getId(),
                batch.getName(),
                uploadedBy.getId(),
                note.getCreatedAt()
        );
    }
    
    public String downloadNote(
            String email,
            Long noteId) {

        // 1. Find student
        User student = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student not found"));

        // 2. Check role
        if (!"STUDENT".equals(student.getRole())) {
            throw new BusinessException(
                    "User is not a student");
        }

        // 3. Find note
        Note note = noteRepository
                .findById(noteId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Note not found"));

        // 4. Get note's batch
        Long batchId =
                note.getBatch().getId();

        // 5. Check enrollment
        boolean enrolled =
                enrollmentRepository
                        .existsByStudentIdAndBatchId(
                                student.getId(),
                                batchId
                        );

        if (!enrolled) {
            throw new BusinessException(
                    "You are not enrolled in this batch");
        }

        // 6. Generate temporary URL
        return supabaseStorageService.createSignedUrl(
                note.getFilePath(),
                300
        );
    }

public Page<AssignmentResponse> getMyAssignments(String email, Pageable pageable) {

    // 1. Find logged-in student
    User student = userRepository.findByEmail(email)
            .orElseThrow(() ->
                    new ResourceNotFoundException("Student not found"));

    // 2. Check role
    if (!"STUDENT".equals(student.getRole())) {
        throw new BusinessException("User is not a student");
    }

    // 3. Get student's enrollments
    List<Enrollment> enrollments =
            enrollmentRepository.findByStudentId(student.getId());

    // 4. If student has no batches
    if (enrollments.isEmpty()) {
        return Page.empty(pageable);
    }

    // 5. Get batch IDs
    List<Long> batchIds = enrollments.stream()
            .map(enrollment -> enrollment.getBatch().getId())
            .toList();

    // 6. Find assignments with pagination
    Page<Assignment> assignments =
            assignmentRepository.findByBatchIdIn(batchIds, pageable);

    // 7. Convert to response
    return assignments.map(this::convertToAssignmentResponse);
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
    
    public String submitAssignment(
            String email,
            Long assignmentId,
            MultipartFile file) throws IOException, java.io.IOException{
        // 1. Find student
        User student = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found"));

        // 2. Check role
        if (!"STUDENT".equals(student.getRole())) {
            throw new  BusinessException(
                    "User is not a student");
        }

        // 3. Find assignment
        Assignment assignment =
                assignmentRepository.findById(assignmentId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Assignment not found"));

        // 4. Check student enrollment
        Long batchId =
                assignment.getBatch().getId();

        boolean enrolled =
                enrollmentRepository
                        .existsByStudentIdAndBatchId(
                                student.getId(),
                                batchId
                        );

        if (!enrolled) {
            throw new  BusinessException(
                    "You are not enrolled in this batch");
        }

        // 5. Check deadline
        if (LocalDateTime.now()
                .isAfter(assignment.getDeadline())) {

            throw new  BusinessException(
                    "Assignment deadline has passed");
        }

        // 6. Check duplicate submission
        boolean alreadySubmitted =
                assignmentSubmissionRepository
                        .findByAssignmentIdAndStudentId(
                                assignmentId,
                                student.getId()
                        )
                        .isPresent();

        if (alreadySubmitted) {
            throw new  BusinessException(
                    "Assignment already submitted");
        }

        // 7. Upload file to Supabase
        String filePath =
                supabaseStorageService
                        .uploadAssignmentFile(
                                file,
                                assignmentId,
                                student.getId()
                        );

        // 8. Save submission
        AssignmentSubmission submission =
                new AssignmentSubmission();

        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setFileName(
                file.getOriginalFilename()
        );
        submission.setFilePath(filePath);
        submission.setSubmittedAt(
                LocalDateTime.now()
        );

        assignmentSubmissionRepository.save(
                submission
        );


AssignmentSubmission savedSubmission =
        assignmentSubmissionRepository.save(submission);

// Notify the assigned teacher
User teacher = assignment.getBatch().getTeacher();

if (teacher != null) {
    notificationService.createNotification(
            teacher.getEmail(),
            "New Assignment Submission",
            student.getName()
                    + " has submitted the assignment: "
                    + assignment.getTitle(),
            "ASSIGNMENT_SUBMISSION"
    );
}

return "Assignment submitted successfully";

    }
    
    

public Page<AttendanceResponse> getMyAttendance(
        String email, Pageable pageable) {

    // 1. Find logged-in student
    User student = userRepository.findByEmail(email)
            .orElseThrow(() ->
                    new ResourceNotFoundException("Student not found"));

    // 2. Check role
    if (!student.getRole().equals("STUDENT")) {
        throw new BusinessException("Access denied");
    }

    // 3. Get attendance records with pagination
    Page<Attendance> attendancePage =
            attendanceRepository.findByStudentId(
                    student.getId(), pageable);

    // 4. Convert Entity into Response
    return attendancePage.map(attendance -> new AttendanceResponse(

            attendance.getId(),
            attendance.getStudent().getId(),
            attendance.getStudent().getName(),
            attendance.getBatch().getId(),
            attendance.getBatch().getName(),
            attendance.getAttendanceDate(),
            attendance.getStatus()

    ));
}

    
    public AttendanceSummaryResponse getMyAttendanceSummary(
            String email) {

        User student = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new  ResourceNotFoundException("Student not found"));

        if (!student.getRole().equals("STUDENT")) {
            throw new  BusinessException("Access denied");
        }

        long total = attendanceRepository
                .countByStudentId(student.getId());

        long present = attendanceRepository
                .countByStudentIdAndStatus(
                        student.getId(),
                        AttendanceStatus.PRESENT);

        long absent = attendanceRepository
                .countByStudentIdAndStatus(
                        student.getId(),
                        AttendanceStatus.ABSENT);

        long late = attendanceRepository
                .countByStudentIdAndStatus(
                        student.getId(),
                        AttendanceStatus.LATE);

        double percentage = total == 0
                ? 0.0
                : (present * 100.0) / total;

        return new AttendanceSummaryResponse(
                total,
                present,
                absent,
                late,
                Math.round(percentage * 100.0) / 100.0
        );
    }
    
    
    public StudentDashboardResponse getDashboard(String email) {

        User student = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Student not found"));

        if (!student.getRole().equals("STUDENT")) {
            throw new  BusinessException("Access denied");
        }

        // Get active enrollments
        long totalBatches =
                enrollmentRepository.countByStudentIdAndStatus(
                        student.getId(),
                        EnrollmentStatus.ACTIVE);

        // Get the student's enrolled batches
        List<Enrollment> enrollments =
                enrollmentRepository.findByStudentIdAndStatus(
                        student.getId(),
                        EnrollmentStatus.ACTIVE);

        List<Long> batchIds = enrollments.stream()
                .map(enrollment -> enrollment.getBatch().getId())
                .distinct()
                .toList();

        // Count assignments in enrolled batches
        long totalAssignments = batchIds.isEmpty() ? 0 :
                assignmentRepository.countByBatchIdIn(batchIds);

        // Count submitted assignments
        long submittedAssignments =
                assignmentSubmissionRepository.countByStudentId(
                        student.getId());

        // Calculate attendance percentage
        long totalAttendance =
                attendanceRepository.countByStudentId(student.getId());

        long presentAttendance =
                attendanceRepository.countByStudentIdAndStatus(
                        student.getId(),
                        AttendanceStatus.PRESENT);

        double attendancePercentage = totalAttendance == 0
                ? 0.0
                : (presentAttendance * 100.0) / totalAttendance;

        attendancePercentage =
                Math.round(attendancePercentage * 100.0) / 100.0;

        return new StudentDashboardResponse(
                totalBatches,
                totalAssignments,
                submittedAssignments,
                attendancePercentage);
    }
    
}
