 
package com.lms.service;

import com.lms.dto.FeePaymentResponse;
import com.lms.dto.FeeRequest;
import com.lms.dto.FeeResponse;
import com.lms.entity.Fee;
import com.lms.entity.FeePayment;
import com.lms.entity.User;
import com.lms.repository.FeePaymentRepository;
import com.lms.repository.FeeRepository;
import com.lms.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class FeeService {

    private final FeeRepository feeRepository;
    private final UserRepository userRepository;
    private final FeePaymentRepository feePaymentRepository;

    public FeeService(
            FeeRepository feeRepository,
            UserRepository userRepository,
            FeePaymentRepository feePaymentRepository) {

        this.feeRepository = feeRepository;
        this.userRepository = userRepository;
        this.feePaymentRepository = feePaymentRepository;
    }

    // 1. Create a fee for a student
    @Transactional
    public FeeResponse createFee(FeeRequest request) {

        User student = userRepository.findById(request.getStudentId())
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        if (!"STUDENT".equals(student.getRole())) {
            throw new RuntimeException(
                    "Fees can only be assigned to students");
        }

        // Prevent duplicate fees
        boolean duplicate = feeRepository
                .existsByStudentIdAndDescriptionAndDueDate(
                        request.getStudentId(),
                        request.getDescription(),
                        request.getDueDate());

        if (duplicate) {
            throw new RuntimeException(
                    "Duplicate fee: this student already has a fee "
                            + "with the same description and due date");
        }

        if (request.getTotalAmount() == null
                || request.getTotalAmount()
                        .compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException(
                    "Fee amount must be greater than zero");
        }

        Fee fee = new Fee();
        fee.setStudent(student);
        fee.setTotalAmount(request.getTotalAmount());
        fee.setPaidAmount(BigDecimal.ZERO);
        fee.setDueDate(request.getDueDate());
        fee.setDescription(request.getDescription());

        Fee savedFee = feeRepository.save(fee);

        return toResponse(savedFee);
    }

    // 2. Get all fees (Admin)

@Transactional(readOnly = true)
public Page<FeeResponse> getAllFees(Pageable pageable) {

    return feeRepository.findAll(pageable)
            .map(this::toResponse);

}


    // 3. Get fees by student ID
@Transactional(readOnly = true)
public Page<FeeResponse> getStudentFees(
        Long studentId, Pageable pageable) {

    return feeRepository.findByStudentId(studentId, pageable)
            .map(this::toResponse);
}

    // 4. Get fees for the logged-in student
@Transactional(readOnly = true)
public Page<FeeResponse> getStudentFeesByEmail(
        String email, Pageable pageable) {

    // 1. Find logged-in student
    User student = userRepository.findByEmail(email)
            .orElseThrow(() ->
                    new RuntimeException("Student not found"));

    // 2. Check role
    if (!"STUDENT".equals(student.getRole())) {
        throw new RuntimeException("Access denied");
    }

    // 3. Get student's fees with pagination
    return feeRepository.findByStudentId(
                    student.getId(), pageable)
            .map(this::toResponse);
}

    // 5. Record a payment and save its history
    @Transactional
    public FeeResponse recordPayment(
            Long feeId,
            BigDecimal paymentAmount,
            String paymentMethod,
            String referenceNumber) {

        if (paymentAmount == null
                || paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException(
                    "Payment amount must be greater than zero");
        }

        Fee fee = feeRepository.findById(feeId)
                .orElseThrow(() ->
                        new RuntimeException("Fee record not found"));

        BigDecimal remaining = fee.getTotalAmount()
                .subtract(fee.getPaidAmount());

        if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException(
                    "This fee has already been fully paid");
        }

        if (paymentAmount.compareTo(remaining) > 0) {
            throw new RuntimeException(
                    "Payment exceeds the remaining balance");
        }

        // Save individual payment history
        FeePayment payment = new FeePayment();
        payment.setFee(fee);
        payment.setAmount(paymentAmount);
        payment.setPaymentMethod(paymentMethod);
        payment.setReferenceNumber(referenceNumber);

        feePaymentRepository.save(payment);

        // Update the cumulative paid amount
        fee.setPaidAmount(
                fee.getPaidAmount().add(paymentAmount));

        Fee savedFee = feeRepository.save(fee);

        return toResponse(savedFee);
    }

    // 6. Get payment history for a fee

@Transactional(readOnly = true)
public Page<FeePaymentResponse> getPaymentHistory(
        Long feeId, Pageable pageable) {

    // 1. Check whether fee exists
    if (!feeRepository.existsById(feeId)) {
        throw new RuntimeException("Fee record not found");
    }

    // 2. Get payment history with pagination
    return feePaymentRepository
            .findByFeeIdOrderByPaymentDateDesc(feeId, pageable)
            .map(payment -> new FeePaymentResponse(
                    payment.getId(),
                    payment.getFee().getId(),
                    payment.getAmount(),
                    payment.getPaymentDate(),
                    payment.getPaymentMethod(),
                    payment.getReferenceNumber()
            ));
}


    // 7. Convert Fee entity into response DTO
    private FeeResponse toResponse(Fee fee) {

        return new FeeResponse(
                fee.getId(),
                fee.getStudent().getId(),
                fee.getStudent().getName(),
                fee.getTotalAmount(),
                fee.getPaidAmount(),
                fee.getDueDate(),
                fee.getStatus(),
                fee.getDescription(),
                fee.getCreatedAt());
    }
}
