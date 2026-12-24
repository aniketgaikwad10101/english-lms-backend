package com.lms.repository;

import com.lms.entity.Enrollment;
import com.lms.entity.EnrollmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository
        extends JpaRepository<Enrollment, Long> {

    boolean existsByStudentIdAndBatchId(
            Long studentId,
            Long batchId
    );

    List<Enrollment> findByBatchId(Long batchId);
    Page<Enrollment> findByBatchId(Long batchId, Pageable pageable);

    List<Enrollment> findByStudentId(Long studentId);
    
    Page<Enrollment> findByStudentId(
            Long studentId,
            Pageable pageable
    );

    List<Enrollment> findByBatchIdAndStatus(
            Long batchId,
            EnrollmentStatus status
    );
    Optional<Enrollment> findByStudentIdAndBatchId(
            Long studentId,
            Long batchId
    );
    long countByBatchIdInAndStatus(
            List<Long> batchIds,
            EnrollmentStatus status);
    
    long countByStudentIdAndStatus(
            Long studentId,
            EnrollmentStatus status);
    
    List<Enrollment> findByStudentIdAndStatus(Long studentId, EnrollmentStatus status);
    
    
}