package com.lms.dto;

import java.time.LocalDateTime;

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
public class NoteResponse {

    private Long id;
    private String title;
    private String description;
    private String fileName;
    private Long batchId;
    private String batchName;
    private Long uploadedBy;
    private LocalDateTime createdAt;

     

    // Getters
}