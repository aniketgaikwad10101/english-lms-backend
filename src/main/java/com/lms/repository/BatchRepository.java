package com.lms.repository;

import com.lms.entity.Batch;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BatchRepository
        extends JpaRepository<Batch, Long> {

    List<Batch> findByTeacherId(Long teacherId);

    boolean existsByIdAndTeacherId(
            Long batchId,
            Long teacherId
    );
    long countByTeacherId(Long teacherId);
    Page<Batch> findAll(Pageable pageable);
 
}