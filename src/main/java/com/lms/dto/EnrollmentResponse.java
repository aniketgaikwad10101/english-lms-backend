package com.lms.dto;

import java.time.LocalDate;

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
public class EnrollmentResponse {

    private Long enrollmentId;

    private Long studentId;

    private String studentName;

    private String studentEmail;

    private String studentPhone;

    private Long batchId;

    private String batchName;

    private LocalDate enrollmentDate;

    private String status;

    

     
}