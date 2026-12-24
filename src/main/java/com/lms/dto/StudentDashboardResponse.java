package com.lms.dto;

public class StudentDashboardResponse {

    private long totalBatches;
    private long totalAssignments;
    private long submittedAssignments;
    private double attendancePercentage;

    public StudentDashboardResponse(
            long totalBatches,
            long totalAssignments,
            long submittedAssignments,
            double attendancePercentage) {

        this.totalBatches = totalBatches;
        this.totalAssignments = totalAssignments;
        this.submittedAssignments = submittedAssignments;
        this.attendancePercentage = attendancePercentage;
    }

    public long getTotalBatches() {
        return totalBatches;
    }

    public long getTotalAssignments() {
        return totalAssignments;
    }

    public long getSubmittedAssignments() {
        return submittedAssignments;
    }

    public double getAttendancePercentage() {
        return attendancePercentage;
    }
}