 
package com.lms.repository;

import com.lms.entity.FeePayment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FeePaymentRepository
        extends JpaRepository<FeePayment, Long> {

    List<FeePayment> findByFeeIdOrderByPaymentDateDesc(Long feeId);
    Page<FeePayment> findByFeeIdOrderByPaymentDateDesc(
            Long feeId, Pageable pageable);
}
