package com.lms.service;

import com.lms.dto.NoteRequest;
import com.lms.dto.NoteResponse;
import com.lms.entity.Batch;
import com.lms.entity.Note;
import com.lms.entity.User;
import com.lms.repository.BatchRepository;
import com.lms.repository.NoteRepository;
import com.lms.repository.UserRepository;
import com.lms.service.NotificationService;
import com.lms.entity.Enrollment;
import com.lms.entity.EnrollmentStatus;
import com.lms.repository.EnrollmentRepository;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;

@Service
public class NoteService {

    private final NoteRepository noteRepository;
    private final BatchRepository batchRepository;
    private final UserRepository userRepository;
    private final SupabaseStorageService supabaseStorageService;
    private final NotificationService notificationService;
    private final EnrollmentRepository enrollmentRepository;

    public NoteService(
            NoteRepository noteRepository,
            BatchRepository batchRepository,
            UserRepository userRepository,
            SupabaseStorageService supabaseStorageService,
            NotificationService notificationService,
            EnrollmentRepository enrollmentRepository) {

        this.noteRepository = noteRepository;
        this.batchRepository = batchRepository;
        this.userRepository = userRepository;
        this.supabaseStorageService = supabaseStorageService;
        this.notificationService = notificationService;
        this.enrollmentRepository = enrollmentRepository;
    }

    public NoteResponse createNote(
            NoteRequest request,
            MultipartFile file,
            String email) throws IOException {

        // 1. Find admin
        User admin = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found"));

        // 2. Check role
        if (!"ADMIN".equals(admin.getRole())) {
            throw new RuntimeException(
                    "Only admin can upload notes");
        }

        // 3. Find batch
        Batch batch = batchRepository
                .findById(request.getBatchId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Batch not found"));

        // 4. Upload file to Supabase
        String filePath =
                supabaseStorageService.uploadFile(
                        file,
                        batch.getId()
                );

        // 5. Create Note
        Note note = new Note();

        note.setTitle(request.getTitle());
        note.setDescription(request.getDescription());
        note.setFileName(file.getOriginalFilename());
        note.setFilePath(filePath);
        note.setBatch(batch);
        note.setUploadedBy(admin);
        note.setCreatedAt(LocalDateTime.now());

        // 6. Save metadata in MySQL
        Note savedNote =
                noteRepository.save(note);
        
     // Notify active students in the batch
        List<Enrollment> enrollments =
                enrollmentRepository.findByBatchIdAndStatus(
                        batch.getId(),
                        EnrollmentStatus.ACTIVE
                );

        for (Enrollment enrollment : enrollments) {
            User student = enrollment.getStudent();

            notificationService.createNotification(
                    student.getEmail(),
                    "New Notes Available",
                    "A new note '" + savedNote.getTitle()
                            + "' has been uploaded for your batch: "
                            + batch.getName(),
                    "NOTE"
            );
        }
     // Notify the assigned teacher about the new note
        User teacher = batch.getTeacher();

        if (teacher != null) {
            notificationService.createNotification(
                    teacher.getEmail(),
                    "New Note Added",
                    "A new note '" + savedNote.getTitle()
                            + "' has been added for your batch: "
                            + batch.getName(),
                    "NOTE"
            );
        }

        // 7. Return response
        return convertToResponse(savedNote);
    }

    private NoteResponse convertToResponse(
            Note note) {

        Batch batch = note.getBatch();
        User user = note.getUploadedBy();

        return new NoteResponse(
                note.getId(),
                note.getTitle(),
                note.getDescription(),
                note.getFileName(),
                batch.getId(),
                batch.getName(),
                user.getId(),
                note.getCreatedAt()
        );
    }
}