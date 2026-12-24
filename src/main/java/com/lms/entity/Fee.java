
package com.lms.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "fees")
public class Fee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO;

    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FeeStatus status = FeeStatus.PENDING;

    private String description;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public Fee() {
    }

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();

        if (paidAmount == null) {
            paidAmount = BigDecimal.ZERO;
        }

        updateStatus();
    }

    public void updateStatus() {
        if (paidAmount == null ||
                paidAmount.compareTo(BigDecimal.ZERO) <= 0) {
            status = FeeStatus.PENDING;
        } else if (totalAmount != null &&
                paidAmount.compareTo(totalAmount) >= 0) {
            status = FeeStatus.PAID;
        } else {
            status = FeeStatus.PARTIALLY_PAID;
        }
    }

    public Long getId() { return id; }

    public User getStudent() { return student; }

    public void setStudent(User student) {
        this.student = student;
    }

    public BigDecimal getTotalAmount() { return totalAmount; }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
        updateStatus();
    }

    public BigDecimal getPaidAmount() { return paidAmount; }

    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
        updateStatus();
    }

    public LocalDate getDueDate() { return dueDate; }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public FeeStatus getStatus() { return status; }

    public String getDescription() { return description; }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
