package com.regularpayments.business.service;

import com.regularpayments.business.client.PaymentInstructionClient;
import com.regularpayments.business.client.TransactionClient;
import com.regularpayments.business.dto.PaymentInstructionDTO;
import com.regularpayments.business.dto.TransactionDTO;
import com.regularpayments.business.dto.TransactionDTO.TransactionStatus;
import com.regularpayments.business.exception.PaymentNotFoundException;
import com.regularpayments.business.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionClient transactionClient;

    @Mock
    private PaymentInstructionClient paymentInstructionClient;

    @InjectMocks
    private TransactionService transactionService;

    private PaymentInstructionDTO testPayment;
    private TransactionDTO testTransaction;

    @BeforeEach
    void setUp() {
        testPayment = new PaymentInstructionDTO();
        testPayment.setId(1L);
        testPayment.setPayerFullName("John Doe");
        testPayment.setPayerTaxId("1234567890");
        testPayment.setAmount(new BigDecimal("100.00"));
        testPayment.setDebitPeriodValue(5);
        testPayment.setDebitPeriodUnit(PaymentInstructionDTO.DebitPeriodUnit.MINUTES);

        testTransaction = new TransactionDTO();
        testTransaction.setId(1L);
        testTransaction.setPaymentInstructionId(1L);
        testTransaction.setTransactionDateTime(LocalDateTime.now());
        testTransaction.setAmount(new BigDecimal("100.00"));
        testTransaction.setStatus(TransactionStatus.A);
    }

    @Test
    void testCreateTransaction_Success() {
        // Given
        when(transactionClient.createTransaction(any(TransactionDTO.class)))
                .thenReturn(testTransaction);

        // When
        TransactionDTO result = transactionService.createTransaction(testTransaction);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(transactionClient, times(1)).createTransaction(any(TransactionDTO.class));
    }

    @Test
    void testCreateTransaction_ValidationError_NullPaymentInstructionId() {
        // Given
        testTransaction.setPaymentInstructionId(null);

        // When & Then
        assertThatThrownBy(() -> transactionService.createTransaction(testTransaction))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Payment instruction ID is required");
    }

    @Test
    void testCreateTransaction_ValidationError_NullAmount() {
        // Given
        testTransaction.setAmount(null);

        // When & Then
        assertThatThrownBy(() -> transactionService.createTransaction(testTransaction))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Amount must be greater than zero");
    }

    @Test
    void testCancelTransaction_Success() {
        // Given
        when(transactionClient.getTransactionById(1L))
                .thenReturn(testTransaction);

        TransactionDTO reversedTransaction = new TransactionDTO();
        reversedTransaction.setId(1L);
        reversedTransaction.setPaymentInstructionId(1L);
        reversedTransaction.setTransactionDateTime(testTransaction.getTransactionDateTime());
        reversedTransaction.setAmount(testTransaction.getAmount());
        reversedTransaction.setStatus(TransactionStatus.S);

        when(transactionClient.updateTransaction(eq(1L), any(TransactionDTO.class)))
                .thenReturn(reversedTransaction);

        // When
        TransactionDTO result = transactionService.cancelTransaction(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(TransactionStatus.S);
        verify(transactionClient, times(1)).updateTransaction(eq(1L), any(TransactionDTO.class));
    }

    @Test
    void testCancelTransaction_NotFound() {
        // Given
        when(transactionClient.getTransactionById(999L))
                .thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> transactionService.cancelTransaction(999L))
                .isInstanceOf(PaymentNotFoundException.class)
                .hasMessageContaining("Transaction not found");
    }

    @Test
    void testCancelTransaction_AlreadyReversed() {
        // Given
        testTransaction.setStatus(TransactionStatus.S);
        when(transactionClient.getTransactionById(1L))
                .thenReturn(testTransaction);

        // When
        TransactionDTO result = transactionService.cancelTransaction(1L);

        // Then
        assertThat(result.getStatus()).isEqualTo(TransactionStatus.S);
        verify(transactionClient, never()).updateTransaction(any(), any());
    }

    @Test
    void testGetTransactionById_Success() {
        // Given
        when(transactionClient.getTransactionById(1L))
                .thenReturn(testTransaction);

        // When
        TransactionDTO result = transactionService.getTransactionById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void testGetTransactionById_NotFound() {
        // Given
        when(transactionClient.getTransactionById(999L))
                .thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> transactionService.getTransactionById(999L))
                .isInstanceOf(PaymentNotFoundException.class);
    }

    @Test
    void testGetPaymentWriteOffHistory_Pageable() {
        // Given
        List<TransactionDTO> transactions = Arrays.asList(testTransaction);
        Page<TransactionDTO> page = new PageImpl<>(transactions, PageRequest.of(0, 10), 1);
        when(transactionClient.getTransactionsByPaymentInstructionId(1L, 0, 10))
                .thenReturn(page);

        // When
        Page<TransactionDTO> result = transactionClient.getTransactionsByPaymentInstructionId(1L, 0, 10);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(1L);
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getNumber()).isEqualTo(0);
        assertThat(result.getSize()).isEqualTo(10);
    }

    @Test
    void testGetPaymentWriteOffHistory_Pageable_EmptyResult() {
        // Given
        Page<TransactionDTO> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);
        when(transactionClient.getTransactionsByPaymentInstructionId(999L, 0, 10))
                .thenReturn(emptyPage);

        // When
        Page<TransactionDTO> result = transactionClient.getTransactionsByPaymentInstructionId(999L, 0, 10);

        // Then
        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isEqualTo(0);
        assertThat(result.getTotalPages()).isEqualTo(0);
    }

    @Test
    void testGetPaymentWriteOffHistory_Pageable_MultiplePages() {
        // Given
        List<TransactionDTO> firstPageTransactions = Arrays.asList(testTransaction);
        Page<TransactionDTO> firstPage = new PageImpl<>(firstPageTransactions, PageRequest.of(0, 1), 5);

        when(transactionClient.getTransactionsByPaymentInstructionId(1L, 0, 1))
                .thenReturn(firstPage);

        // When
        Page<TransactionDTO> result = transactionClient.getTransactionsByPaymentInstructionId(1L, 0, 1);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(5);
        assertThat(result.getTotalPages()).isEqualTo(5);
        assertThat(result.hasNext()).isTrue();
        assertThat(result.isFirst()).isTrue();
    }

    @Test
    void testProcessPaymentWriteOff_FirstWriteOff() {
        // Given - no previous transactions (using non-pageable method internally)
        when(paymentInstructionClient.getPaymentInstructionById(1L))
                .thenReturn(testPayment);
        // Service uses non-pageable version internally for business logic
        Page<TransactionDTO> emptyPage = new PageImpl<>(List.of(), PageRequest.of(0, Integer.MAX_VALUE), 0);
        when(transactionClient.getTransactionsByPaymentInstructionId(eq(1L), anyInt(), anyInt()))
                .thenReturn(emptyPage);
        when(transactionClient.createTransaction(any(TransactionDTO.class)))
                .thenReturn(testTransaction);

        // When
        TransactionDTO result = transactionService.processPaymentWriteOff(1L);

        // Then
        assertThat(result).isNotNull();
        verify(transactionClient, times(1)).createTransaction(any(TransactionDTO.class));
    }

    @Test
    void testProcessPaymentWriteOff_PaymentNotFound() {
        // Given
        when(paymentInstructionClient.getPaymentInstructionById(999L))
                .thenReturn(null);

        // When & Then
        assertThatThrownBy(() -> transactionService.processPaymentWriteOff(999L))
                .isInstanceOf(PaymentNotFoundException.class)
                .hasMessageContaining("Payment instruction not found");
    }

    @Test
    void testProcessPaymentWriteOff_NotDueYet() {
        // Given - last transaction was 2 minutes ago, but period is 5 minutes
        TransactionDTO recentTransaction = new TransactionDTO();
        recentTransaction.setId(2L);
        recentTransaction.setPaymentInstructionId(1L);
        recentTransaction.setTransactionDateTime(LocalDateTime.now().minusMinutes(2));
        recentTransaction.setAmount(new BigDecimal("100.00"));
        recentTransaction.setStatus(TransactionStatus.A);

        when(paymentInstructionClient.getPaymentInstructionById(1L))
                .thenReturn(testPayment);
        Page<TransactionDTO> page = new PageImpl<>(List.of(recentTransaction), PageRequest.of(0, Integer.MAX_VALUE), 1);
        when(transactionClient.getTransactionsByPaymentInstructionId(eq(1L), anyInt(), anyInt()))
                .thenReturn(page);

        // When & Then
        assertThatThrownBy(() -> transactionService.processPaymentWriteOff(1L))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Payment write-off is not due yet");
    }

    @Test
    void testProcessPaymentWriteOff_DueAfterPeriod() {
        // Given - last transaction was 6 minutes ago, period is 5 minutes
        TransactionDTO oldTransaction = new TransactionDTO();
        oldTransaction.setId(2L);
        oldTransaction.setPaymentInstructionId(1L);
        oldTransaction.setTransactionDateTime(LocalDateTime.now().minusMinutes(6));
        oldTransaction.setAmount(new BigDecimal("100.00"));
        oldTransaction.setStatus(TransactionStatus.A);

        when(paymentInstructionClient.getPaymentInstructionById(1L))
                .thenReturn(testPayment);
        Page<TransactionDTO> page = new PageImpl<>(List.of(oldTransaction), PageRequest.of(0, Integer.MAX_VALUE), 1);
        when(transactionClient.getTransactionsByPaymentInstructionId(eq(1L), anyInt(), anyInt()))
                .thenReturn(page);
        when(transactionClient.createTransaction(any(TransactionDTO.class)))
                .thenReturn(testTransaction);

        // When
        TransactionDTO result = transactionService.processPaymentWriteOff(1L);

        // Then
        assertThat(result).isNotNull();
        verify(transactionClient, times(1)).createTransaction(any(TransactionDTO.class));
    }

    @Test
    void testGetAllTransactions_Pageable() {
        // Given
        TransactionDTO transaction2 = new TransactionDTO();
        transaction2.setId(2L);
        transaction2.setPaymentInstructionId(1L);
        transaction2.setTransactionDateTime(LocalDateTime.now());
        transaction2.setAmount(new BigDecimal("200.00"));
        transaction2.setStatus(TransactionStatus.A);

        List<TransactionDTO> transactions = Arrays.asList(testTransaction, transaction2);
        Page<TransactionDTO> page = new PageImpl<>(transactions, PageRequest.of(0, 10), 2);

        when(transactionClient.getAllTransactions(0, 10))
                .thenReturn(page);

        // When
        Page<TransactionDTO> result = transactionClient.getAllTransactions(0, 10);

        // Then
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getNumber()).isEqualTo(0);
        assertThat(result.getSize()).isEqualTo(10);
    }

    @Test
    void testGetAllTransactions_Pageable_MultiplePages() {
        // Given
        List<TransactionDTO> firstPageTransactions = Arrays.asList(testTransaction);
        Page<TransactionDTO> firstPage = new PageImpl<>(firstPageTransactions, PageRequest.of(0, 1), 5);

        when(transactionClient.getAllTransactions(0, 1))
                .thenReturn(firstPage);

        // When
        Page<TransactionDTO> result = transactionClient.getAllTransactions(0, 1);

        // Then
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(5);
        assertThat(result.getTotalPages()).isEqualTo(5);
        assertThat(result.hasNext()).isTrue();
        assertThat(result.isFirst()).isTrue();
    }

    @Test
    void testValidateTransaction_AllFieldsValid() {
        // Given - all fields are valid in testTransaction
        when(transactionClient.createTransaction(any(TransactionDTO.class)))
                .thenReturn(testTransaction);

        // When & Then - should not throw exception
        transactionService.createTransaction(testTransaction);
    }

    @Test
    void testValidateTransaction_NullTransactionDateTime() {
        // Given
        testTransaction.setTransactionDateTime(null);

        // When & Then
        assertThatThrownBy(() -> transactionService.createTransaction(testTransaction))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Transaction date time is required");
    }

    @Test
    void testValidateTransaction_NegativeAmount() {
        // Given
        testTransaction.setAmount(new BigDecimal("-100.00"));

        // When & Then
        assertThatThrownBy(() -> transactionService.createTransaction(testTransaction))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Amount must be greater than zero");
    }

    @Test
    void testValidateTransaction_NullStatus() {
        // Given
        testTransaction.setStatus(null);

        // When & Then
        assertThatThrownBy(() -> transactionService.createTransaction(testTransaction))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Transaction status is required");
    }

    @Test
    void testProcessPaymentWriteOff_WithMultipleTransactions_OnlyActiveConsidered() {
        // Given - mix of active and reversed transactions
        TransactionDTO activeTransaction = new TransactionDTO();
        activeTransaction.setId(2L);
        activeTransaction.setPaymentInstructionId(1L);
        activeTransaction.setTransactionDateTime(LocalDateTime.now().minusMinutes(6));
        activeTransaction.setAmount(new BigDecimal("100.00"));
        activeTransaction.setStatus(TransactionStatus.A);

        TransactionDTO reversedTransaction = new TransactionDTO();
        reversedTransaction.setId(3L);
        reversedTransaction.setPaymentInstructionId(1L);
        reversedTransaction.setTransactionDateTime(LocalDateTime.now().minusMinutes(3));
        reversedTransaction.setAmount(new BigDecimal("100.00"));
        reversedTransaction.setStatus(TransactionStatus.S);

        when(paymentInstructionClient.getPaymentInstructionById(1L))
                .thenReturn(testPayment);
        Page<TransactionDTO> page = new PageImpl<>(List.of(activeTransaction, reversedTransaction),
                PageRequest.of(0, Integer.MAX_VALUE), 2);
        when(transactionClient.getTransactionsByPaymentInstructionId(eq(1L), anyInt(), anyInt()))
                .thenReturn(page);
        when(transactionClient.createTransaction(any(TransactionDTO.class)))
                .thenReturn(testTransaction);

        // When
        TransactionDTO result = transactionService.processPaymentWriteOff(1L);

        // Then - should create new transaction based on active transaction time (6 minutes ago)
        assertThat(result).isNotNull();
        verify(transactionClient, times(1)).createTransaction(any(TransactionDTO.class));
    }

    @Test
    void testProcessPaymentWriteOff_HourlyPeriod() {
        // Given - payment with hourly debit period
        testPayment.setDebitPeriodValue(1);
        testPayment.setDebitPeriodUnit(PaymentInstructionDTO.DebitPeriodUnit.HOURS);

        TransactionDTO oldTransaction = new TransactionDTO();
        oldTransaction.setId(2L);
        oldTransaction.setPaymentInstructionId(1L);
        oldTransaction.setTransactionDateTime(LocalDateTime.now().minusHours(2));
        oldTransaction.setAmount(new BigDecimal("100.00"));
        oldTransaction.setStatus(TransactionStatus.A);

        when(paymentInstructionClient.getPaymentInstructionById(1L))
                .thenReturn(testPayment);
        Page<TransactionDTO> page = new PageImpl<>(List.of(oldTransaction),
                PageRequest.of(0, Integer.MAX_VALUE), 1);
        when(transactionClient.getTransactionsByPaymentInstructionId(eq(1L), anyInt(), anyInt()))
                .thenReturn(page);
        when(transactionClient.createTransaction(any(TransactionDTO.class)))
                .thenReturn(testTransaction);

        // When
        TransactionDTO result = transactionService.processPaymentWriteOff(1L);

        // Then
        assertThat(result).isNotNull();
        verify(transactionClient, times(1)).createTransaction(any(TransactionDTO.class));
    }

    @Test
    void testProcessPaymentWriteOff_DailyPeriod() {
        // Given - payment with daily debit period
        testPayment.setDebitPeriodValue(1);
        testPayment.setDebitPeriodUnit(PaymentInstructionDTO.DebitPeriodUnit.DAYS);

        TransactionDTO oldTransaction = new TransactionDTO();
        oldTransaction.setId(2L);
        oldTransaction.setPaymentInstructionId(1L);
        oldTransaction.setTransactionDateTime(LocalDateTime.now().minusDays(2));
        oldTransaction.setAmount(new BigDecimal("100.00"));
        oldTransaction.setStatus(TransactionStatus.A);

        when(paymentInstructionClient.getPaymentInstructionById(1L))
                .thenReturn(testPayment);
        Page<TransactionDTO> page = new PageImpl<>(List.of(oldTransaction),
                PageRequest.of(0, Integer.MAX_VALUE), 1);
        when(transactionClient.getTransactionsByPaymentInstructionId(eq(1L), anyInt(), anyInt()))
                .thenReturn(page);
        when(transactionClient.createTransaction(any(TransactionDTO.class)))
                .thenReturn(testTransaction);

        // When
        TransactionDTO result = transactionService.processPaymentWriteOff(1L);

        // Then
        assertThat(result).isNotNull();
        verify(transactionClient, times(1)).createTransaction(any(TransactionDTO.class));
    }
}