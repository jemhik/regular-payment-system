package com.regularpayments.business.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDTO {

    private Long id;

    @NotNull(message = "Payment instruction ID is required")
    private Long paymentInstructionId;

    private LocalDateTime transactionDateTime;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotNull(message = "Status is required")
    private TransactionStatus status;

    private LocalDateTime createdAt;

    public enum TransactionStatus {
        A, // Active
        S  // Storno
    }
}
