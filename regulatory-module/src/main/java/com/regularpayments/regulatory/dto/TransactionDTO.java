package com.regularpayments.regulatory.dto;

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
    private Long paymentInstructionId;
    private LocalDateTime transactionDateTime;
    private BigDecimal amount;
    private TransactionStatus status;
}
