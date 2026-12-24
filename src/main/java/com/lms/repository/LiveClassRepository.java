package com.lms.repository;

import com.lms.entity.LiveClass;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LiveClassRepository
        extends JpaRepository<LiveClass, Long> {

    List<LiveClass> findByBatchId(Long batchId);
    
    Page<LiveClass> findByBatchIdIn(
            List<Long> batchIds,
            Pageable pageable
    );

    List<LiveClass> findByBatchIdAndDate(
            Long batchId,
            LocalDate date
    );
    Page<LiveClass> findByBatchId(Long batchId, Pageable pageable);

    // Get live classes from multiple batches
    List<LiveClass> findByBatchIdIn(List<Long> batchIds);
}