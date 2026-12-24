package com.lms.service;

import com.lms.entity.Assignment;
import com.lms.entity.AssignmentSubmission;
import com.lms.entity.Attendance;
import com.lms.entity.AttendanceStatus;
import com.lms.entity.Batch;
import com.lms.entity.Enrollment;
import com.lms.entity.EnrollmentStatus;
import com.lms.entity.LiveClass;
import com.lms.entity.Note;
import com.lms.entity.User;
import com.lms.repository.AssignmentRepository;
import com.lms.repository.AssignmentSubmissionRepository;
import com.lms.repository.AttendanceRepository;
import com.lms.repository.BatchRepository;
import com.lms.repository.EnrollmentRepository;
import com.lms.repository.LiveClassRepository;
import com.lms.repository.NoteRepository;
import com.lms.repository.UserRepository;
import com.lms.dto.AssignmentSubmissionResponse;
import com.lms.dto.AttendanceRequest;
import com.lms.dto.AttendanceResponse;
import com.lms.dto.EnrollmentResponse;
import com.lms.dto.EvaluateSubmissionRequest;
import com.lms.dto.LiveClassResponse;
import com.lms.dto.NoteResponse;
import com.lms.dto.TeacherDashboardResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

 

@Service
public class TeacherService {

	private final EnrollmentRepository enrollmentRepository;
	private BatchRepository batchRepository;
	private UserRepository userRepository;
	private final LiveClassRepository liveClassRepository;
	private final NoteRepository noteRepository;
	private final AssignmentRepository assignmentRepository;
	private final AttendanceRepository attendanceRepository;
	private final NotificationService notificationService;
	private final EmailService emailService;
	 
	private final SupabaseStorageService supabaseStorageService;
	
	 private final AssignmentSubmissionRepository assignmentSubmissionRepository;
	

	public TeacherService(
	        BatchRepository batchRepository,
	        UserRepository userRepository,
	        EnrollmentRepository enrollmentRepository,
	        LiveClassRepository liveClassRepository,
	        NoteRepository noteRepository,
	        AssignmentRepository assignmentRepository,
	        AssignmentSubmissionRepository assignmentSubmissionRepository,
	        AttendanceRepository attendanceRepository,
	        SupabaseStorageService supabaseStorageService,
	        NotificationService notificationService,
	        EmailService emailService
	     ) {

	    this.batchRepository = batchRepository;
	    this.userRepository = userRepository;
	    this.enrollmentRepository = enrollmentRepository;
	    this.liveClassRepository=liveClassRepository;
	    this.noteRepository=noteRepository;
	    this.assignmentRepository=assignmentRepository;
	    this.assignmentSubmissionRepository=assignmentSubmissionRepository;
	    this.attendanceRepository=attendanceRepository;
	    this.supabaseStorageService=supabaseStorageService;
	    this.notificationService = notificationService;
	    this.emailService=emailService;
	}

    public List<Batch> getMyBatches(String email) {

        User teacher = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Teacher not found"
                        )
                );

        if (!"TEACHER".equals(teacher.getRole())) {

            throw new RuntimeException(
                    "User is not a teacher"
            );
        }

        return batchRepository
                .findByTeacherId(teacher.getId());
    }
    public Page<EnrollmentResponse> getStudentsFromBatch(
            String email,
            Long batchId,
            Pageable pageable) {

        User teacher = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Teacher not found"));

        if (!"TEACHER".equals(teacher.getRole())) {
            throw new RuntimeException("User is not a teacher");
        }

        boolean isMyBatch =
                batchRepository.existsByIdAndTeacherId(
                        batchId,
                        teacher.getId());

        if (!isMyBatch) {
            throw new RuntimeException(
                    "This batch is not assigned to you");
        }

        Page<Enrollment> enrollments =
                enrollmentRepository.findByBatchId(batchId, pageable);

        return enrollments.map(enrollment -> {
            User student = enrollment.getStudent();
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
    
    public Page<LiveClassResponse> getMyLiveClasses(
            String email, Pageable pageable) {

        // 1. Find teacher
        User teacher = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Teacher not found"));

        // 2. Check role
        if (!"TEACHER".equals(teacher.getRole())) {
            throw new RuntimeException("User is not a teacher");
        }

        // 3. Get teacher's batches
        List<Batch> batches =
                batchRepository.findByTeacherId(teacher.getId());

        // 4. Get batch IDs
        List<Long> batchIds = batches.stream()
                .map(Batch::getId)
                .toList();

        // 5. If teacher has no batches
        if (batchIds.isEmpty()) {
            return Page.empty(pageable);
        }

        // 6. Get paginated live classes
        Page<LiveClass> liveClasses =
                liveClassRepository.findByBatchIdIn(
                        batchIds, pageable);

        // 7. Convert to response
        return liveClasses.map(this::convertToLiveClassResponse);
    }
    
    
    public Page<NoteResponse> getMyNotes(
            String email, Pageable pageable) {

        // 1. Find logged-in teacher
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Teacher not found"));

        // 2. Check role
        if (!"TEACHER".equals(teacher.getRole())) {
            throw new RuntimeException("User is not a teacher");
        }

        // 3. Get teacher's batches
        List<Batch> batches =
                batchRepository.findByTeacherId(teacher.getId());

        // 4. If teacher has no batches
        if (batches.isEmpty()) {
            return Page.empty(pageable);
        }

        // 5. Get batch IDs
        List<Long> batchIds = batches.stream()
                .map(Batch::getId)
                .toList();

        // 6. Get paginated notes
        Page<Note> notes =
                noteRepository.findByBatchIdIn(
                        batchIds, pageable);

        // 7. Convert to response
        return notes.map(this::convertToNoteResponse);
    }
    
    
    public String downloadNote(String email, Long noteId) {

        // 1. Find logged-in teacher
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        // 2. Check role
        if (!"TEACHER".equals(teacher.getRole())) {
            throw new RuntimeException("User is not a teacher");
        }

        // 3. Find note
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new RuntimeException("Note not found"));

        // 4. Get note's batch
        Long batchId = note.getBatch().getId();

        // 5. Check whether this batch belongs to teacher
        boolean assigned = batchRepository
                .existsByIdAndTeacherId(batchId, teacher.getId());

        if (!assigned) {
            throw new RuntimeException(
                    "You are not assigned to this batch");
        }

        // 6. Generate temporary download URL
        return supabaseStorageService.createSignedUrl(
                note.getFilePath(),
                300
        );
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
    
    public Page<AssignmentSubmissionResponse> getMyAssignmentSubmissions(
            String email, Pageable pageable) {

        // 1. Find teacher
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Teacher not found"));

        // 2. Check role
        if (!"TEACHER".equals(teacher.getRole())) {
            throw new RuntimeException("User is not a teacher");
        }

        // 3. Get teacher's batches
        List<Batch> batches =
                batchRepository.findByTeacherId(teacher.getId());

        if (batches.isEmpty()) {
            return Page.empty(pageable);
        }

        // 4. Get batch IDs
        List<Long> batchIds = batches.stream()
                .map(Batch::getId)
                .toList();

        // 5. Get assignments from teacher's batches
        List<Assignment> assignments =
                assignmentRepository.findByBatchIdIn(batchIds);

        if (assignments.isEmpty()) {
            return Page.empty(pageable);
        }

        // 6. Get assignment IDs
        List<Long> assignmentIds = assignments.stream()
                .map(Assignment::getId)
                .toList();

        // 7. Get paginated submissions
        Page<AssignmentSubmission> submissions =
                assignmentSubmissionRepository.findByAssignmentIdIn(
                        assignmentIds, pageable);

        // 8. Convert to response
        return submissions.map(this::convertToSubmissionResponse);
    }
    
    private AssignmentSubmissionResponse
    convertToSubmissionResponse(
            AssignmentSubmission submission) {

        Assignment assignment =
                submission.getAssignment();

        User student =
                submission.getStudent();

        return new AssignmentSubmissionResponse(
                submission.getId(),

                assignment.getId(),
                assignment.getTitle(),

                student.getId(),
                student.getName(),
                student.getEmail(),

                submission.getFileName(),
                submission.getSubmittedAt(),

                submission.getMarks(),
                submission.getFeedback()
        );
    }
    
    public AssignmentSubmissionResponse evaluateSubmission(
            String email,
            Long submissionId,
            EvaluateSubmissionRequest request) {

        // 1. Find logged-in teacher
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Teacher not found"));

        if (!"TEACHER".equals(teacher.getRole())) {
            throw new RuntimeException("User is not a teacher");
        }

        // 2. Find submission
        AssignmentSubmission submission =
                assignmentSubmissionRepository.findById(submissionId)
                        .orElseThrow(() ->
                                new RuntimeException("Submission not found"));

        // 3. Get assignment and its batch
        Assignment assignment = submission.getAssignment();
        Long batchId = assignment.getBatch().getId();

        // 4. Check teacher's batch assignment
        boolean assigned = batchRepository
                .existsByIdAndTeacherId(batchId, teacher.getId());

        if (!assigned) {
            throw new RuntimeException(
                    "You cannot evaluate submissions from this batch");
        }

        // 5. Validate marks
        if (request.getMarks() == null || request.getMarks() < 0) {
            throw new RuntimeException("Marks cannot be negative");
        }

        // 6. Save marks and feedback
        submission.setMarks(request.getMarks());
        submission.setFeedback(request.getFeedback());

        AssignmentSubmission saved =
                assignmentSubmissionRepository.save(submission);
        notificationService.createNotification(
                submission.getStudent().getEmail(),
                "Assignment Graded",
                "Your assignment '" + submission.getAssignment().getTitle()
                        + "' has been reviewed. Please check your result.",
                "ASSIGNMENT_GRADED"
        );

        // 7. Return response
        return convertToSubmissionResponse(saved);
    }
    
//    ##  teacher take attendance to student
    
    
    public AttendanceResponse markAttendance(
            String email,
            AttendanceRequest request) {

        // 1. Find logged-in teacher
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Teacher not found"));

        if (!"TEACHER".equals(teacher.getRole())) {
            throw new RuntimeException("User is not a teacher");
        }

        // 2. Find batch
        Batch batch = batchRepository.findById(request.getBatchId())
                .orElseThrow(() ->
                        new RuntimeException("Batch not found"));

        // 3. Check whether batch belongs to teacher
        boolean assigned = batchRepository
                .existsByIdAndTeacherId(
                        batch.getId(),
                        teacher.getId()
                );

        if (!assigned) {
            throw new RuntimeException(
                    "You are not assigned to this batch");
        }

        // 4. Find student
        User student = userRepository.findById(request.getStudentId())
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        if (!"STUDENT".equals(student.getRole())) {
            throw new RuntimeException("User is not a student");
        }

        // 5. Check student enrollment
        boolean enrolled = enrollmentRepository
                .existsByStudentIdAndBatchId(
                        student.getId(),
                        batch.getId()
                );

        if (!enrolled) {
            throw new RuntimeException(
                    "Student is not enrolled in this batch");
        }

        // 6. Check for existing attendance
        Optional<Attendance> existing =
                attendanceRepository
                        .findByStudentIdAndBatchIdAndAttendanceDate(
                                student.getId(),
                                batch.getId(),
                                request.getAttendanceDate()
                        );

        if (existing.isPresent()) {
            throw new RuntimeException(
                    "Attendance already marked for this date");
        }

        // 7. Create attendance record
        Attendance attendance = new Attendance();

        attendance.setStudent(student);
        attendance.setBatch(batch);
        attendance.setMarkedBy(teacher);
        attendance.setAttendanceDate(request.getAttendanceDate());
        attendance.setStatus(request.getStatus());
        attendance.setCreatedAt(LocalDateTime.now());

        // 8. Save
        Attendance saved = attendanceRepository.save(attendance);

     // Send email only when student is absent
     if (saved.getStatus() == AttendanceStatus.ABSENT) {

         String to = student.getEmail();

         String subject = "Attendance Alert - You Were Marked Absent";

         String message = "Hello " + student.getName() + ",\n\n"
                 + "You have been marked ABSENT for today's class.\n\n"
                 + "Batch: " + batch.getName() + "\n"
                 + "Date: " + saved.getAttendanceDate() + "\n\n"
                 + "Please contact your teacher if you believe this is incorrect.\n\n"
                 + "Regards,\n"
                 + "LMS Team";

         emailService.sendEmail(to, subject, message);
     }

notificationService.createNotification(
        student.getEmail(),
        "Attendance Updated",
        "Your attendance for "
                + saved.getAttendanceDate()
                + " in batch "
                + batch.getName()
                + " has been marked as "
                + saved.getStatus()
                + ".",
        "ATTENDANCE"
);


        // 9. Return DTO
        return new AttendanceResponse(
                saved.getId(),
                student.getId(),
                student.getName(),
                batch.getId(),
                batch.getName(),
                saved.getAttendanceDate(),
                saved.getStatus()
        );
    }
    
    public List<AttendanceResponse> getBatchAttendance(
            String email,
            Long batchId,
            LocalDate attendanceDate) {

        // 1. Find logged-in teacher
        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Teacher not found"));

        if (!"TEACHER".equals(teacher.getRole())) {
            throw new RuntimeException("User is not a teacher");
        }

        // 2. Check batch exists
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() ->
                        new RuntimeException("Batch not found"));

        // 3. Verify teacher owns this batch
        boolean assigned = batchRepository
                .existsByIdAndTeacherId(batchId, teacher.getId());

        if (!assigned) {
            throw new RuntimeException(
                    "You are not assigned to this batch");
        }

        // 4. Find attendance for the requested date
        List<Attendance> records =
                attendanceRepository.findByBatchIdAndAttendanceDate(
                        batchId, attendanceDate);

        // 5. Convert entities to DTOs
        return records.stream()
                .map(attendance -> new AttendanceResponse(
                        attendance.getId(),
                        attendance.getStudent().getId(),
                        attendance.getStudent().getName(),
                        attendance.getBatch().getId(),
                        attendance.getBatch().getName(),
                        attendance.getAttendanceDate(),
                        attendance.getStatus()
                ))
                .toList();
    }
    
    public TeacherDashboardResponse getDashboard(String email) {

        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Teacher not found"));

        if (!teacher.getRole().equals("TEACHER")) {
            throw new RuntimeException("Access denied");
        }

        List<Batch> batches =
                batchRepository.findByTeacherId(teacher.getId());

        List<Long> batchIds = batches.stream()
                .map(Batch::getId)
                .toList();

        long totalBatches = batches.size();

        long totalStudents = batchIds.isEmpty() ? 0 :
                enrollmentRepository.countByBatchIdInAndStatus(
                        batchIds, EnrollmentStatus.ACTIVE);

        long totalAssignments = batchIds.isEmpty() ? 0 :
                assignmentRepository.countByBatchIdIn(batchIds);

        long totalAttendanceRecords = batchIds.isEmpty() ? 0 :
                attendanceRepository.countByBatchIdIn(batchIds);

        return new TeacherDashboardResponse(
                totalBatches,
                totalStudents,
                totalAssignments,
                totalAttendanceRecords
        );
    }
    public NoteResponse uploadNote(
            String email,
            Long batchId,
            String title,
            String description,
            MultipartFile file) {

        User teacher = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Teacher not found"));

        if (!"TEACHER".equals(teacher.getRole())) {
            throw new RuntimeException("User is not a teacher");
        }

        // Check that this batch belongs to the logged-in teacher
        if (!batchRepository.existsByIdAndTeacherId(
                batchId, teacher.getId())) {
            throw new RuntimeException(
                    "You are not assigned to this batch");
        }

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Please select a file");
        }

        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() ->
                        new RuntimeException("Batch not found"));

        // Upload file and get its storage path
        String filePath;

        try {
            filePath = supabaseStorageService.uploadFile(file, batchId);
        } catch (Exception e) {
            e.printStackTrace(); // Console mein original error dekho
            throw new RuntimeException("File upload failed: " + e.getMessage(), e);
        }

        // Save note details in the database
        Note note = new Note();
        note.setTitle(title);
        note.setDescription(description);
        note.setFileName(file.getOriginalFilename());
        note.setFilePath(filePath);
        note.setBatch(batch);
        note.setUploadedBy(teacher);
        note.setCreatedAt(LocalDateTime.now());

        Note savedNote = noteRepository.save(note);

        return convertToNoteResponse(savedNote);
    }
    
}