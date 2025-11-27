package com.regularpayments.dao.controller;

import com.regularpayments.dao.dto.TransactionDTO;
import com.regularpayments.dao.entity.Transaction;
import com.regularpayments.dao.mapper.TransactionMapper;
import com.regularpayments.dao.repository.TransactionRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/dao/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionRepository repository;
    private final TransactionMapper mapper;


    @PostMapping
    public ResponseEntity<TransactionDTO> createTransaction(@Valid @RequestBody TransactionDTO dto) {
        Transaction entity = mapper.toEntity(dto);
        Transaction saved = repository.save(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(saved));
    }


    @PutMapping("/{id}")
    public ResponseEntity<TransactionDTO> updateTransaction(
            @PathVariable Long id,
            @Valid @RequestBody TransactionDTO dto) {
        return repository.findById(id)
                .map(existing -> {
                    mapper.updateEntityFromDTO(dto, existing);
                    Transaction updated = repository.save(existing);
                    return ResponseEntity.ok(mapper.toDTO(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }


    @GetMapping("/{id}")
    public ResponseEntity<TransactionDTO> getTransactionById(@PathVariable Long id) {
        return repository.findById(id)
                .map(entity -> ResponseEntity.ok(mapper.toDTO(entity)))
                .orElse(ResponseEntity.notFound().build());
    }


    @GetMapping("/by-payment/{paymentInstructionId}")
    public ResponseEntity<Page<TransactionDTO>> getTransactionsByPaymentInstructionId(
            @PathVariable Long paymentInstructionId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "transactionDateTime") String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
        Page<TransactionDTO> result = repository.findByPaymentInstructionId(paymentInstructionId, pageable)
                .map(mapper::toDTO);
        return ResponseEntity.ok(result);
    }


    @GetMapping("/latest-by-payment/{paymentInstructionId}")
    public ResponseEntity<TransactionDTO> getLatestTransactionByPaymentInstructionId(
            @PathVariable Long paymentInstructionId) {
        return repository.findLatestByPaymentInstructionId(paymentInstructionId)
                .map(entity -> ResponseEntity.ok(mapper.toDTO(entity)))
                .orElse(ResponseEntity.notFound().build());
    }


    @GetMapping
    public ResponseEntity<Page<TransactionDTO>> getAllTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "transactionDateTime") String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
        Page<TransactionDTO> result = repository.findAll(pageable)
                .map(mapper::toDTO);
        return ResponseEntity.ok(result);
    }
}
