package com.lms.repository;

import com.lms.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AssignmentRepository
        extends JpaRepository<Assignment, Long> {

    List<Assignment> findByBatchId(Long batchId);

    List<Assignment> findByBatchIdIn(List<Long> batchIds);
    long countByBatchIdIn(List<Long> batchIds);
    Page<Assignment> findByBatchIdIn(
            List<Long> batchIds,
            Pageable pageable
    );
    
}