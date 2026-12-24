package com.lms.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class StudentBatchResponse {

    private Long batchId;
    private String batchName;

    private Long courseId;
    private String courseName;
    private String courseDescription;

    private Long teacherId;
    private String teacherName;

    private LocalDate startDate;
    private LocalDate endDate;

    private LocalTime startTime;
    private LocalTime endTime;

    private String enrollmentStatus;

     
}