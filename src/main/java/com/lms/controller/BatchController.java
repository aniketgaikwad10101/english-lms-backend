package com.lms.controller;

import com.lms.dto.BatchRequest;
import com.lms.entity.Batch;
import com.lms.service.BatchService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/batches")
public class BatchController {

    private final BatchService batchService;

    public BatchController(BatchService batchService) {
        this.batchService = batchService;
    }

    @PostMapping
    public ResponseEntity<Batch> createBatch(
            @Valid @RequestBody BatchRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(batchService.createBatch(request));
    }

    @GetMapping("/batches")
    public ResponseEntity<Page<Batch>> getAllBatches(
            Pageable pageable) {

        return ResponseEntity.ok(
                batchService.getAllBatches(pageable)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Batch> getBatchById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                batchService.getBatchById(id)
        );
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Batch> updateBatch(
            @PathVariable Long id,
            @Valid @RequestBody BatchRequest request) {

        return ResponseEntity.ok(
                batchService.updateBatch(id, request)
        );
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBatch(
            @PathVariable Long id) {

        batchService.deleteBatch(id);

        return ResponseEntity.ok(
                "Batch deleted successfully"
        );
    }
}