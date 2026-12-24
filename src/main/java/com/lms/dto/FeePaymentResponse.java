
package com.lms.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class FeePaymentResponse {

    private Long id;
    private Long feeId;
    private BigDecimal amount;
    private LocalDateTime paymentDate;
    private String paymentMethod;
    private String referenceNumber;

    public FeePaymentResponse(
            Long id,
            Long feeId,
            BigDecimal amount,
            LocalDateTime paymentDate,
            String paymentMethod,
            String referenceNumber) {

        this.id = id;
        this.feeId = feeId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.referenceNumber = referenceNumber;
    }

    public Long getId() {
        return id;
    }

    public Long getFeeId() {
        return feeId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }
}
