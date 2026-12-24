package com.lms.controller;

import com.lms.dto.NoteRequest;
import com.lms.dto.NoteResponse;
import com.lms.service.NoteService;



import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.http.MediaType;
import java.io.IOException;

@RestController
@RequestMapping("/api/admin/notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    
    public ResponseEntity<NoteResponse> createNote(

            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("batchId") Long batchId,
            @RequestPart("file") MultipartFile file,
            Authentication authentication) throws IOException {

        NoteRequest request = new NoteRequest();

        request.setTitle(title);
        request.setDescription(description);
        request.setBatchId(batchId);

        String email = authentication.getName();

        NoteResponse response =
                noteService.createNote(
                        request,
                        file,
                        email
                );

        return ResponseEntity.ok(response);
    }
}