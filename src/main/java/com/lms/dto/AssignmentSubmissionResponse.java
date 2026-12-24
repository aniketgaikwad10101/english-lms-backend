package com.lms.dto;

import java.time.LocalDateTime;

public class AssignmentSubmissionResponse {

    private Long id;

    private Long assignmentId;
    private String assignmentTitle;

    private Long studentId;
    private String studentName;
    private String studentEmail;

    private String fileName;
    private LocalDateTime submittedAt;

    private Integer marks;
    private String feedback;

    public AssignmentSubmissionResponse(
            Long id,
            Long assignmentId,
            String assignmentTitle,
            Long studentId,
            String studentName,
            String studentEmail,
            String fileName,
            LocalDateTime submittedAt,
            Integer marks,
            String feedback) {

        this.id = id;
        this.assignmentId = assignmentId;
        this.assignmentTitle = assignmentTitle;
        this.studentId = studentId;
        this.studentName = studentName;
        this.studentEmail = studentEmail;
        this.fileName = fileName;
        this.submittedAt = submittedAt;
        this.marks = marks;
        this.feedback = feedback;
    }

    public Long getId() {
        return id;
    }

    public Long getAssignmentId() {
        return assignmentId;
    }

    public String getAssignmentTitle() {
        return assignmentTitle;
    }

    public Long getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentEmail() {
        return studentEmail;
    }

    public String getFileName() {
        return fileName;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public Integer getMarks() {
        return marks;
    }

    public String getFeedback() {
        return feedback;
    }
}