package com.regularpayments.dao.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Entity
@Table(name = "regular_payment_instructions", indexes = {
        @Index(name = "idx_payer_id", columnList = "payer_id"),
        @Index(name = "idx_recipient_id", columnList = "recipient_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegularPaymentInstruction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payer_id", nullable = false)
    private User payer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id", nullable = false)
    private Recipient recipient;

    @Column(name = "debit_period_value", nullable = false)
    private Integer debitPeriodValue;

    @Column(name = "debit_period_unit", nullable = false)
    @Enumerated(EnumType.STRING)
    private DebitPeriodUnit debitPeriodUnit;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum DebitPeriodUnit {
        MINUTES,
        HOURS,
        DAYS
    }
}
