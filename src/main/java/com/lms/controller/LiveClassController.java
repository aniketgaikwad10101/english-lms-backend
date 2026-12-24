package com.lms.controller;

import com.lms.dto.LiveClassRequest;
import com.lms.dto.LiveClassResponse;
import com.lms.service.LiveClassService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import jakarta.validation.Valid;

 
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/api/admin/live-classes")
public class LiveClassController {

   
    private LiveClassService liveClassService;
    
    public LiveClassController(LiveClassService liveClassService) {
		// TODO Auto-generated constructor stub
    	this.liveClassService=liveClassService;
	}

    // CREATE LIVE CLASS
    @PostMapping
    public ResponseEntity<LiveClassResponse> createLiveClass(
            @Valid @RequestBody LiveClassRequest request) {

        return ResponseEntity.ok(
                liveClassService.createLiveClass(request)
        );
    }

    // GET ALL LIVE CLASSES OF A BATCH
    @GetMapping("/batch/{batchId}")
    public Page<LiveClassResponse> getClassesByBatch(
            @PathVariable Long batchId,
            Pageable pageable) {
        return liveClassService.getClassesByBatch(batchId, pageable);
    }
    
    
    @PutMapping("/{id}")
    public ResponseEntity<LiveClassResponse> updateLiveClass(
            @PathVariable Long id,
            @Valid @RequestBody LiveClassRequest request) {

        return ResponseEntity.ok(
                liveClassService.updateLiveClass(id, request)
        );
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteLiveClass(
            @PathVariable Long id) {

        liveClassService.deleteLiveClass(id);

        return ResponseEntity.ok(
                "Live class deleted successfully"
        );
    }
}