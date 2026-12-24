
package com.lms.repository;

import com.lms.entity.Fee;
import com.lms.entity.FeePayment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface FeeRepository extends JpaRepository<Fee, Long> {

    List<Fee> findByStudentId(Long studentId);
    
    boolean existsByStudentIdAndDescriptionAndDueDate(
            Long studentId,
            String description,
            LocalDate dueDate
    );
    Page<Fee> findByStudentId(
            Long studentId, Pageable pageable);
    
}
