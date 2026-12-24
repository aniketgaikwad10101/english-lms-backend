package com.lms.repository;

import com.lms.entity.Assignment;
import com.lms.entity.AssignmentSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface AssignmentSubmissionRepository
        extends JpaRepository<AssignmentSubmission, Long> {

	@Modifying
    @Query("DELETE FROM AssignmentSubmission s WHERE s.assignment.id = :assignmentId")
    void deleteByAssignmentId(@Param("assignmentId")  Long assignmentId);
	
    Optional<AssignmentSubmission>
    findByAssignmentIdAndStudentId(
            Long assignmentId,
            Long studentId
    );

    List<AssignmentSubmission>
    findByAssignmentId(Long assignmentId);
    
    Page<AssignmentSubmission> findByAssignmentIdIn(
            List<Long> assignmentIds,
            Pageable pageable
    );

    List<AssignmentSubmission>
    findByStudentId(Long studentId);
    
    long countByStudentId(Long studentId);
    
}