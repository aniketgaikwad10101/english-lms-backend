package com.lms.dto;

import java.time.LocalDateTime;

public class AssignmentResponse {

    private Long id;
    private String title;
    private String description;
    private LocalDateTime deadline;

    private Long batchId;
    private String batchName;

    private Long createdBy;
    private LocalDateTime createdAt;

    public AssignmentResponse(
            Long id,
            String title,
            String description,
            LocalDateTime deadline,
            Long batchId,
            String batchName,
            Long createdBy,
            LocalDateTime createdAt) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.deadline = deadline;
        this.batchId = batchId;
        this.batchName = batchName;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public Long getBatchId() {
        return batchId;
    }

    public String getBatchName() {
        return batchName;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}