package com.lms.repository;

import com.lms.entity.Attendance;
import com.lms.entity.AttendanceStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository
        extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByStudentIdAndBatchIdAndAttendanceDate(
            Long studentId,
            Long batchId,
            LocalDate attendanceDate
    );

    List<Attendance> findByBatchIdAndAttendanceDate(
            Long batchId,
            LocalDate attendanceDate
    );

//    List<Attendance> findByStudentId(Long studentId);
    Page<Attendance> findByStudentId(
            Long studentId,
            Pageable pageable
    );

    List<Attendance> findByBatchId(Long batchId);
    long countByStudentId(Long studentId);

    long countByStudentIdAndStatus(
            Long studentId,
            AttendanceStatus status);
    
    long countByBatchIdIn(List<Long> batchIds);
    
    
}