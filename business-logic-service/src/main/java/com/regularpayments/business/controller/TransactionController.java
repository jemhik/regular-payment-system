package com.regularpayments.business.controller;

import com.regularpayments.business.dto.TransactionDTO;
import com.regularpayments.business.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/business/transactions")
@RequiredArgsConstructor
@Slf4j
public class TransactionController {

    private final TransactionService transactionService;


    @PostMapping
    public ResponseEntity<TransactionDTO> createTransaction(@Valid @RequestBody TransactionDTO dto) {
        log.info("Received request to create transaction");
        TransactionDTO created = transactionService.createTransaction(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }


    @PostMapping("/write-off/{paymentInstructionId}")
    public ResponseEntity<TransactionDTO> processPaymentWriteOff(@PathVariable Long paymentInstructionId) {
        log.info("Received request to process write-off for payment instruction ID: {}", paymentInstructionId);
        TransactionDTO transaction = transactionService.processPaymentWriteOff(paymentInstructionId);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }


    @PutMapping("/{transactionId}/cancel")
    public ResponseEntity<TransactionDTO> cancelTransaction(@PathVariable Long transactionId) {
        log.info("Received request to cancel transaction with ID: {}", transactionId);
        TransactionDTO cancelled = transactionService.cancelTransaction(transactionId);
        return ResponseEntity.ok(cancelled);
    }


    @GetMapping("/{id}")
    public ResponseEntity<TransactionDTO> getTransactionById(@PathVariable Long id) {
        log.info("Received request to get transaction with ID: {}", id);
        TransactionDTO transaction = transactionService.getTransactionById(id);
        return ResponseEntity.ok(transaction);
    }


    @GetMapping("/history/{paymentInstructionId}")
    public ResponseEntity<Page<TransactionDTO>> getPaymentWriteOffHistory(
            @PathVariable Long paymentInstructionId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("Received request to get write-off history for payment instruction ID: {} (page={}, size={})", paymentInstructionId, page, size);
        Page<TransactionDTO> history = transactionService.getPaymentWriteOffHistory(paymentInstructionId, page, size);
        return ResponseEntity.ok(history);
    }


    @GetMapping
    public ResponseEntity<Page<TransactionDTO>> getAllTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("Received request to get all transactions (page={}, size={})", page, size);
        Page<TransactionDTO> transactions = transactionService.getAllTransactions(page, size);
        return ResponseEntity.ok(transactions);
    }
}
