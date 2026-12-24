package com.lms.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@NoArgsConstructor
@Getter
@Setter
@ToString

public class TeacherDashboardResponse {

    private long totalBatches;
    private long totalStudents;
    private long totalAssignments;
    private long totalAttendanceRecords;

    public TeacherDashboardResponse(
            long totalBatches,
            long totalStudents,
            long totalAssignments,
            long totalAttendanceRecords) {
        this.totalBatches = totalBatches;
        this.totalStudents = totalStudents;
        this.totalAssignments = totalAssignments;
        this.totalAttendanceRecords = totalAttendanceRecords;
    }

     
}
