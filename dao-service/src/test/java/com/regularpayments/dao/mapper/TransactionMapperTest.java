package com.regularpayments.dao.mapper;

import com.regularpayments.dao.dto.TransactionDTO;
import com.regularpayments.dao.entity.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for TransactionMapper
 */
class TransactionMapperTest {

    private TransactionMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new TransactionMapper();
    }

    @Test
    void testToDTO_Success() {
        // Given
        Transaction entity = new Transaction();
        entity.setId(1L);
        entity.setPaymentInstructionId(100L);
        entity.setTransactionDateTime(LocalDateTime.of(2025, 11, 25, 18, 0));
        entity.setAmount(new BigDecimal("250.50"));
        entity.setStatus(Transaction.TransactionStatus.A);
        entity.setCreatedAt(LocalDateTime.of(2025, 11, 25, 17, 0));

        // When
        TransactionDTO dto = mapper.toDTO(entity);

        // Then
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getPaymentInstructionId()).isEqualTo(100L);
        assertThat(dto.getTransactionDateTime()).isEqualTo(LocalDateTime.of(2025, 11, 25, 18, 0));
        assertThat(dto.getAmount()).isEqualByComparingTo(new BigDecimal("250.50"));
        assertThat(dto.getStatus()).isEqualTo(Transaction.TransactionStatus.A);
        assertThat(dto.getCreatedAt()).isEqualTo(LocalDateTime.of(2025, 11, 25, 17, 0));
    }

    @Test
    void testToDTO_NullEntity() {
        // When
        TransactionDTO dto = mapper.toDTO(null);

        // Then
        assertThat(dto).isNull();
    }

    @Test
    void testToEntity_Success() {
        // Given
        TransactionDTO dto = new TransactionDTO();
        dto.setId(1L);
        dto.setPaymentInstructionId(100L);
        dto.setTransactionDateTime(LocalDateTime.of(2025, 11, 25, 18, 0));
        dto.setAmount(new BigDecimal("250.50"));
        dto.setStatus(Transaction.TransactionStatus.A);

        // When
        Transaction entity = mapper.toEntity(dto);

        // Then
        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isEqualTo(1L);
        assertThat(entity.getPaymentInstructionId()).isEqualTo(100L);
        assertThat(entity.getTransactionDateTime()).isEqualTo(LocalDateTime.of(2025, 11, 25, 18, 0));
        assertThat(entity.getAmount()).isEqualByComparingTo(new BigDecimal("250.50"));
        assertThat(entity.getStatus()).isEqualTo(Transaction.TransactionStatus.A);
    }

    @Test
    void testToEntity_NullDTO() {
        // When
        Transaction entity = mapper.toEntity(null);

        // Then
        assertThat(entity).isNull();
    }

    @Test
    void testUpdateEntityFromDTO_Success() {
        // Given
        TransactionDTO dto = new TransactionDTO();
        dto.setPaymentInstructionId(200L);
        dto.setTransactionDateTime(LocalDateTime.of(2025, 11, 26, 10, 0));
        dto.setAmount(new BigDecimal("500.00"));
        dto.setStatus(Transaction.TransactionStatus.S);

        Transaction entity = new Transaction();
        entity.setId(1L);
        entity.setPaymentInstructionId(100L);
        entity.setTransactionDateTime(LocalDateTime.of(2025, 11, 25, 18, 0));
        entity.setAmount(new BigDecimal("250.50"));
        entity.setStatus(Transaction.TransactionStatus.A);

        // When
        mapper.updateEntityFromDTO(dto, entity);

        // Then
        assertThat(entity.getId()).isEqualTo(1L); // ID should not change
        assertThat(entity.getPaymentInstructionId()).isEqualTo(200L);
        assertThat(entity.getTransactionDateTime()).isEqualTo(LocalDateTime.of(2025, 11, 26, 10, 0));
        assertThat(entity.getAmount()).isEqualByComparingTo(new BigDecimal("500.00"));
        assertThat(entity.getStatus()).isEqualTo(Transaction.TransactionStatus.S);
    }

    @Test
    void testToDTO_ReversedStatus() {
        // Given
        Transaction entity = new Transaction();
        entity.setId(2L);
        entity.setPaymentInstructionId(200L);
        entity.setTransactionDateTime(LocalDateTime.of(2025, 11, 25, 20, 0));
        entity.setAmount(new BigDecimal("100.00"));
        entity.setStatus(Transaction.TransactionStatus.S);

        // When
        TransactionDTO dto = mapper.toDTO(entity);

        // Then
        assertThat(dto).isNotNull();
        assertThat(dto.getStatus()).isEqualTo(Transaction.TransactionStatus.S);
    }

    @Test
    void testRoundTripConversion() {
        // Given
        Transaction originalEntity = new Transaction();
        originalEntity.setId(3L);
        originalEntity.setPaymentInstructionId(300L);
        originalEntity.setTransactionDateTime(LocalDateTime.of(2025, 11, 25, 22, 0));
        originalEntity.setAmount(new BigDecimal("750.75"));
        originalEntity.setStatus(Transaction.TransactionStatus.A);
        originalEntity.setCreatedAt(LocalDateTime.of(2025, 11, 25, 21, 0));

        // When - convert to DTO and back to Entity
        TransactionDTO dto = mapper.toDTO(originalEntity);
        Transaction resultEntity = mapper.toEntity(dto);

        // Then
        assertThat(resultEntity.getId()).isEqualTo(originalEntity.getId());
        assertThat(resultEntity.getPaymentInstructionId()).isEqualTo(originalEntity.getPaymentInstructionId());
        assertThat(resultEntity.getTransactionDateTime()).isEqualTo(originalEntity.getTransactionDateTime());
        assertThat(resultEntity.getAmount()).isEqualByComparingTo(originalEntity.getAmount());
        assertThat(resultEntity.getStatus()).isEqualTo(originalEntity.getStatus());
    }
}
