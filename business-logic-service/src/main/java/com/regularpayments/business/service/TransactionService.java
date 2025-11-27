package com.regularpayments.business.service;

import com.regularpayments.business.client.PaymentInstructionClient;
import com.regularpayments.business.client.TransactionClient;
import com.regularpayments.business.dto.PaymentInstructionDTO;
import com.regularpayments.business.dto.PaymentInstructionDTO.DebitPeriodUnit;
import com.regularpayments.business.dto.TransactionDTO;
import com.regularpayments.business.dto.TransactionDTO.TransactionStatus;
import com.regularpayments.business.exception.PaymentNotFoundException;
import com.regularpayments.business.exception.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionClient transactionClient;
    private final PaymentInstructionClient paymentInstructionClient;


    public TransactionDTO createTransaction(TransactionDTO dto) {
        log.info("Creating transaction for payment instruction ID: {}", dto.getPaymentInstructionId());

        validateTransaction(dto);

        TransactionDTO result = transactionClient.createTransaction(dto);

        if (result != null) {
            log.info("Transaction created successfully with ID: {}", result.getId());
            return result;
        }

        throw new RuntimeException("Failed to create transaction");
    }


    public TransactionDTO cancelTransaction(Long transactionId) {
        log.info("Canceling transaction with ID: {}", transactionId);

        TransactionDTO transaction = transactionClient.getTransactionById(transactionId);

        if (transaction == null) {
            throw new PaymentNotFoundException("Transaction not found with ID: " + transactionId);
        }

        if (transaction.getStatus() == TransactionStatus.S) {
            log.warn("Transaction {} is already reversed", transactionId);
            return transaction;
        }

        transaction.setStatus(TransactionStatus.S);

        TransactionDTO result = transactionClient.updateTransaction(transactionId, transaction);

        if (result != null) {
            log.info("Transaction {} marked as reversed", transactionId);
            return result;
        }

        throw new RuntimeException("Failed to cancel transaction");
    }


    public TransactionDTO getTransactionById(Long id) {
        log.info("Retrieving transaction with ID: {}", id);

        TransactionDTO result = transactionClient.getTransactionById(id);

        if (result != null) {
            return result;
        }

        throw new PaymentNotFoundException("Transaction not found with ID: " + id);
    }


    public Page<TransactionDTO> getPaymentWriteOffHistory(Long paymentInstructionId, int page, int size) {
        log.info("Retrieving write-off history for payment instruction ID: {} (page={}, size={})", paymentInstructionId, page, size);

        return transactionClient.getTransactionsByPaymentInstructionId(paymentInstructionId, page, size);
    }


    public TransactionDTO processPaymentWriteOff(Long paymentInstructionId) {
        log.info("Processing payment write-off for payment instruction ID: {}", paymentInstructionId);

        PaymentInstructionDTO payment = paymentInstructionClient.getPaymentInstructionById(paymentInstructionId);

        if (payment == null) {
            throw new PaymentNotFoundException("Payment instruction not found with ID: " + paymentInstructionId);
        }

        Page<TransactionDTO> transactionsPage = transactionClient.getTransactionsByPaymentInstructionId(paymentInstructionId, 0, 20);

        LocalDateTime lastWriteOffTime = null;

        if (transactionsPage != null && !transactionsPage.isEmpty()) {
            lastWriteOffTime = transactionsPage.getContent().stream()
                    .filter(t -> t.getStatus() == TransactionStatus.A)
                    .map(TransactionDTO::getTransactionDateTime)
                    .max(LocalDateTime::compareTo)
                    .orElse(null);
        }

        if (shouldWriteOff(payment.getDebitPeriodValue(), payment.getDebitPeriodUnit(), lastWriteOffTime)) {
            log.info("Write-off needed for payment instruction ID: {}", paymentInstructionId);

            TransactionDTO newTransaction = new TransactionDTO();
            newTransaction.setPaymentInstructionId(paymentInstructionId);
            newTransaction.setTransactionDateTime(LocalDateTime.now());
            newTransaction.setAmount(payment.getAmount());
            newTransaction.setStatus(TransactionStatus.A);

            return createTransaction(newTransaction);
        } else {
            log.info("Write-off not needed for payment instruction ID: {}", paymentInstructionId);
            throw new ValidationException("Payment write-off is not due yet");
        }
    }


    private boolean shouldWriteOff(Integer debitPeriodValue, DebitPeriodUnit debitPeriodUnit,
                                   LocalDateTime lastWriteOffTime) {
        if (lastWriteOffTime == null) {
            return true;
        }

        if (debitPeriodValue == null || debitPeriodUnit == null) {
            log.error("Invalid debit period: value={}, unit={}", debitPeriodValue, debitPeriodUnit);
            throw new ValidationException("Invalid debit period configuration");
        }

        LocalDateTime now = LocalDateTime.now();

        LocalDateTime nextWriteOffTime = switch (debitPeriodUnit) {
            case MINUTES -> lastWriteOffTime.plusMinutes(debitPeriodValue);
            case HOURS -> lastWriteOffTime.plusHours(debitPeriodValue);
            case DAYS -> lastWriteOffTime.plusDays(debitPeriodValue);
        };

        log.debug("Last write-off: {}, Next write-off: {}, Now: {}", lastWriteOffTime, nextWriteOffTime, now);

        return now.isAfter(nextWriteOffTime) || now.isEqual(nextWriteOffTime);
    }


    private void validateTransaction(TransactionDTO dto) {
        if (dto.getPaymentInstructionId() == null) {
            throw new ValidationException("Payment instruction ID is required");
        }

        if (dto.getTransactionDateTime() == null) {
            throw new ValidationException("Transaction date time is required");
        }

        if (dto.getAmount() == null || dto.getAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Amount must be greater than zero");
        }

        if (dto.getStatus() == null) {
            throw new ValidationException("Transaction status is required");
        }
    }


    public Page<TransactionDTO> getAllTransactions(int page, int size) {
        log.info("Retrieving all transactions (page={}, size={})", page, size);

        return transactionClient.getAllTransactions(page, size);
    }
}