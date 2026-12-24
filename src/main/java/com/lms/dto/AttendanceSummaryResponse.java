package com.lms.dto;

public class AttendanceSummaryResponse {

    private Long totalClasses;
    private Long presentClasses;
    private Long absentClasses;
    private Long lateClasses;
    private double attendancePercentage;

    public AttendanceSummaryResponse(
            Long totalClasses,
            Long presentClasses,
            Long absentClasses,
            Long lateClasses,
            double attendancePercentage) {
        this.totalClasses = totalClasses;
        this.presentClasses = presentClasses;
        this.absentClasses = absentClasses;
        this.lateClasses = lateClasses;
        this.attendancePercentage = attendancePercentage;
    }

    public Long getTotalClasses() {
        return totalClasses;
    }

    public Long getPresentClasses() {
        return presentClasses;
    }

    public Long getAbsentClasses() {
        return absentClasses;
    }

    public Long getLateClasses() {
        return lateClasses;
    }

    public double getAttendancePercentage() {
        return attendancePercentage;
    }
}
