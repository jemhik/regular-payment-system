package com.regularpayments.regulatory.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentInstructionDTO {

    private Long id;
    private String payerFullName;
    private String payerTaxId;
    private String payerCardNumber;
    private String recipientAccount;
    private String recipientMfo;
    private String recipientEdrpou;
    private String recipientName;
    private String debitPeriod;
    private BigDecimal amount;
}
