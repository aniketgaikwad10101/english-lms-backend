package com.lms.repository;

import com.lms.entity.Note;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NoteRepository
        extends JpaRepository<Note, Long> {

    List<Note> findByBatchId(Long batchId);

    List<Note> findByBatchIdIn(List<Long> batchIds);
    Page<Note> findByBatchIdIn(
            List<Long> batchIds,
            Pageable pageable
    );
}