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
public class LiveClassResponse {

    private Long id;

    private String title;

    private Long batchId;

    private String batchName;

    private LocalDate date;

    private LocalTime startTime;

    private LocalTime endTime;

    private String meetingLink;

     
}