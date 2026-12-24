
package com.lms.controller;

import com.lms.dto.FeePaymentRequest;
import com.lms.dto.FeePaymentResponse;
import com.lms.dto.FeeRequest;
import com.lms.dto.FeeResponse;
import com.lms.service.FeeService;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
 
import java.util.List;

@RestController
@RequestMapping("/api")
public class FeeController {

    private final FeeService feeService;

    public FeeController(FeeService feeService) {
        this.feeService = feeService;
    }

    // Admin: Assign fee to a student
    @PostMapping("/admin/fees")
    public ResponseEntity<FeeResponse> createFee(
            @Valid @RequestBody FeeRequest request) {

        return ResponseEntity.ok(
                feeService.createFee(request));
    }

    // Admin: View all fees
    @GetMapping("/fees")
    public ResponseEntity<Page<FeeResponse>> getAllFees(
            Pageable pageable) {

        return ResponseEntity.ok(
                feeService.getAllFees(pageable)
        );
    }

    // Admin: Record a payment
    @PostMapping("/admin/fees/{feeId}/payments")
    public ResponseEntity<FeeResponse> recordPayment(
            @PathVariable Long feeId,
            @Valid @RequestBody FeePaymentRequest request) {

        return ResponseEntity.ok(
                feeService.recordPayment(
                        feeId,
                        request.getAmount(),
                        request.getPaymentMethod(),
                        request.getReferenceNumber()
                )
        );
    }

    // Student: View own fees
    @GetMapping("/my-fees")
    public ResponseEntity<Page<FeeResponse>> getStudentFeesByEmail(
            Authentication authentication,
            Pageable pageable) {

        String email = authentication.getName();

        return ResponseEntity.ok(
                feeService.getStudentFeesByEmail(email, pageable)
        );
    }
    
    @GetMapping("/{feeId}/payments")
    public ResponseEntity<Page<FeePaymentResponse>> getPaymentHistory(
            @PathVariable Long feeId,
            Pageable pageable) {

        return ResponseEntity.ok(
                feeService.getPaymentHistory(feeId, pageable)
        );
    }
}
