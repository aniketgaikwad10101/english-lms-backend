
package com.lms.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.lms.entity.FeeStatus;

public class FeeResponse {

    private Long id;
    private Long studentId;
    private String studentName;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal remainingAmount;
    private LocalDate dueDate;
    private FeeStatus status;
    private String description;
    private LocalDateTime createdAt;

    public FeeResponse(
            Long id,
            Long studentId,
            String studentName,
            BigDecimal totalAmount,
            BigDecimal paidAmount,
            LocalDate dueDate,
            FeeStatus status,
            String description,
            LocalDateTime createdAt) {

        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.totalAmount = totalAmount;
        this.paidAmount = paidAmount;
        this.remainingAmount = totalAmount.subtract(paidAmount);
        this.dueDate = dueDate;
        this.status = status;
        this.description = description;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public Long getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public BigDecimal getRemainingAmount() { return remainingAmount; }
    public LocalDate getDueDate() { return dueDate; }
    public FeeStatus getStatus() { return status; }
    public String getDescription() { return description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
