package com.regularpayments.dao.controller;

import com.regularpayments.dao.dto.PaymentInstructionDTO;
import com.regularpayments.dao.entity.RegularPaymentInstruction;
import com.regularpayments.dao.mapper.RegularPaymentInstructionMapper;
import com.regularpayments.dao.repository.RegularPaymentInstructionRepository;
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
@RequestMapping("/api/dao/payments")
@RequiredArgsConstructor
public class PaymentInstructionController {

    private final RegularPaymentInstructionRepository repository;
    private final RegularPaymentInstructionMapper mapper;


    @PostMapping
    public ResponseEntity<PaymentInstructionDTO> createPaymentInstruction(
            @Valid @RequestBody PaymentInstructionDTO dto) {
        RegularPaymentInstruction entity = mapper.toEntity(dto);
        RegularPaymentInstruction saved = repository.save(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDTO(saved));
    }


    @PutMapping("/{id}")
    public ResponseEntity<PaymentInstructionDTO> updatePaymentInstruction(
            @PathVariable Long id,
            @Valid @RequestBody PaymentInstructionDTO dto) {
        return repository.findById(id)
                .map(existing -> {
                    mapper.updateEntityFromDTO(dto, existing);
                    RegularPaymentInstruction updated = repository.save(existing);
                    return ResponseEntity.ok(mapper.toDTO(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePaymentInstruction(@PathVariable Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }


    @GetMapping("/{id}")
    public ResponseEntity<PaymentInstructionDTO> getPaymentInstructionById(@PathVariable Long id) {
        return repository.findById(id)
                .map(entity -> ResponseEntity.ok(mapper.toDTO(entity)))
                .orElse(ResponseEntity.notFound().build());
    }


    @GetMapping("/by-payer/{payerTaxId}")
    public ResponseEntity<Page<PaymentInstructionDTO>> getPaymentInstructionsByPayerTaxId(
            @PathVariable String payerTaxId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
        Page<PaymentInstructionDTO> result = repository.findByPayerTaxId(payerTaxId, pageable)
                .map(mapper::toDTO);
        return ResponseEntity.ok(result);
    }


    @GetMapping("/by-recipient/{recipientEdrpou}")
    public ResponseEntity<Page<PaymentInstructionDTO>> getPaymentInstructionsByRecipientEdrpou(
            @PathVariable String recipientEdrpou,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
        Page<PaymentInstructionDTO> result = repository.findByRecipientEdrpou(recipientEdrpou, pageable)
                .map(mapper::toDTO);
        return ResponseEntity.ok(result);
    }


    @GetMapping
    public ResponseEntity<Page<PaymentInstructionDTO>> getAllPaymentInstructions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
        Page<PaymentInstructionDTO> result = repository.findAllWithDetails(pageable)
                .map(mapper::toDTO);
        return ResponseEntity.ok(result);
    }
}
