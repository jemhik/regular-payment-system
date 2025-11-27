package com.regularpayments.business.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentInstructionDTO {

    private Long id;

    @NotBlank(message = "Payer full name is required")
    private String payerFullName;

    @NotBlank(message = "Payer tax ID is required")
    @Pattern(regexp = "\\d{10}", message = "Payer tax ID (RNOKPP) must be exactly 10 digits")
    private String payerTaxId;

    @NotBlank(message = "Payer card number is required")
    @Pattern(regexp = "\\d{16}", message = "Card number must be 16 digits")
    private String payerCardNumber;

    @NotBlank(message = "Recipient account is required")
    private String recipientAccount;

    @NotBlank(message = "Recipient MFO is required")
    private String recipientMfo;

    @NotBlank(message = "Recipient EDRPOU is required")
    @Pattern(regexp = "\\d{8}", message = "Recipient EDRPOU must be exactly 8 digits")
    private String recipientEdrpou;

    @NotBlank(message = "Recipient name is required")
    private String recipientName;

    @NotNull(message = "Debit period value is required")
    @Positive(message = "Debit period value must be positive")
    private Integer debitPeriodValue;

    @NotNull(message = "Debit period unit is required")
    private DebitPeriodUnit debitPeriodUnit;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public enum DebitPeriodUnit {
        MINUTES,
        HOURS,
        DAYS
    }
}
