package com.regularpayments.dao.repository;

import com.regularpayments.dao.entity.Transaction;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for TransactionRepository
 */
@DataJpaTest
class TransactionRepositoryTest {

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    void testSaveTransaction() {
        // Given
        Transaction transaction = createTransaction(1L, new BigDecimal("100.00"));

        // When
        Transaction saved = transactionRepository.save(transaction);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getPaymentInstructionId()).isEqualTo(1L);
        assertThat(saved.getAmount()).isEqualByComparingTo(new BigDecimal("100.00"));
        assertThat(saved.getStatus()).isEqualTo(Transaction.TransactionStatus.A);
    }

    @Test
    void testFindByPaymentInstructionId() {
        // Given
        Transaction transaction1 = createTransaction(1L, new BigDecimal("100.00"));
        transactionRepository.save(transaction1);

        Transaction transaction2 = createTransaction(1L, new BigDecimal("150.00"));
        transactionRepository.save(transaction2);

        Transaction transaction3 = createTransaction(2L, new BigDecimal("200.00"));
        transactionRepository.save(transaction3);

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Transaction> result = transactionRepository.findByPaymentInstructionId(1L, pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent()).allMatch(t -> t.getPaymentInstructionId().equals(1L));
    }

    @Test
    void testFindLatestByPaymentInstructionId() {
        // Given
        LocalDateTime now = LocalDateTime.now();

        Transaction transaction1 = createTransaction(1L, new BigDecimal("100.00"));
        transaction1.setTransactionDateTime(now.minusHours(2));
        transactionRepository.save(transaction1);

        Transaction transaction2 = createTransaction(1L, new BigDecimal("150.00"));
        transaction2.setTransactionDateTime(now.minusHours(1));
        transactionRepository.save(transaction2);

        Transaction transaction3 = createTransaction(1L, new BigDecimal("200.00"));
        transaction3.setTransactionDateTime(now);
        transactionRepository.save(transaction3);

        // When
        Optional<Transaction> latest = transactionRepository.findLatestByPaymentInstructionId(1L);

        // Then
        assertThat(latest).isPresent();
        assertThat(latest.get().getAmount()).isEqualByComparingTo(new BigDecimal("200.00"));
        assertThat(latest.get().getTransactionDateTime()).isEqualTo(now);
    }

    @Test
    void testFindLatestByPaymentInstructionId_NoTransactions() {
        // When
        Optional<Transaction> latest = transactionRepository.findLatestByPaymentInstructionId(999L);

        // Then
        assertThat(latest).isEmpty();
    }

    @Test
    void testTransactionPagination() {
        // Given - create 5 transactions for the same payment instruction
        for (int i = 0; i < 5; i++) {
            Transaction transaction = createTransaction(1L, new BigDecimal("100.00").add(new BigDecimal(i)));
            transactionRepository.save(transaction);
        }

        Pageable pageable = PageRequest.of(0, 2);

        // When
        Page<Transaction> firstPage = transactionRepository.findByPaymentInstructionId(1L, pageable);

        // Then
        assertThat(firstPage.getContent()).hasSize(2);
        assertThat(firstPage.getTotalElements()).isEqualTo(5);
        assertThat(firstPage.getTotalPages()).isEqualTo(3);
        assertThat(firstPage.hasNext()).isTrue();
    }

    @Test
    void testUpdateTransactionStatus() {
        // Given
        Transaction transaction = createTransaction(1L, new BigDecimal("100.00"));
        Transaction saved = transactionRepository.save(transaction);

        // When - update status to reversed
        saved.setStatus(Transaction.TransactionStatus.S);
        Transaction updated = transactionRepository.save(saved);

        // Then
        assertThat(updated.getStatus()).isEqualTo(Transaction.TransactionStatus.S);
    }

    @Test
    void testTransactionCreatedAtTimestamp() {
        // Given
        Transaction transaction = createTransaction(1L, new BigDecimal("100.00"));
        transaction.setTransactionDateTime(null); // Let @PrePersist set it

        // When
        Transaction saved = transactionRepository.save(transaction);

        // Then
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getTransactionDateTime()).isNotNull();
    }

    @Test
    void testDeleteTransaction() {
        // Given
        Transaction transaction = createTransaction(1L, new BigDecimal("100.00"));
        Transaction saved = transactionRepository.save(transaction);
        Long id = saved.getId();

        // When
        transactionRepository.deleteById(id);

        // Then
        assertThat(transactionRepository.findById(id)).isEmpty();
    }

    @Test
    void testFindAllTransactions() {
        // Given
        transactionRepository.save(createTransaction(1L, new BigDecimal("100.00")));
        transactionRepository.save(createTransaction(2L, new BigDecimal("200.00")));
        transactionRepository.save(createTransaction(3L, new BigDecimal("300.00")));

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<Transaction> result = transactionRepository.findAll(pageable);

        // Then
        assertThat(result.getContent()).hasSize(3);
        assertThat(result.getTotalElements()).isEqualTo(3);
    }

    private Transaction createTransaction(Long paymentInstructionId, BigDecimal amount) {
        Transaction transaction = new Transaction();
        transaction.setPaymentInstructionId(paymentInstructionId);
        transaction.setTransactionDateTime(LocalDateTime.now());
        transaction.setAmount(amount);
        transaction.setStatus(Transaction.TransactionStatus.A);
        return transaction;
    }
}
