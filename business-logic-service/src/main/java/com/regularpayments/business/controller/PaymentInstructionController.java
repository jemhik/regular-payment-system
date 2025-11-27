package com.regularpayments.business.controller;

import com.regularpayments.business.dto.PaymentInstructionDTO;
import com.regularpayments.business.service.PaymentInstructionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/business/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentInstructionController {

    private final PaymentInstructionService paymentInstructionService;


    @PostMapping
    public ResponseEntity<PaymentInstructionDTO> createPaymentInstruction(
            @Valid @RequestBody PaymentInstructionDTO dto) {
        log.info("Received request to create payment instruction");
        PaymentInstructionDTO created = paymentInstructionService.createPaymentInstruction(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }


    @PutMapping("/{id}")
    public ResponseEntity<PaymentInstructionDTO> updatePaymentInstruction(
            @PathVariable Long id,
            @Valid @RequestBody PaymentInstructionDTO dto) {
        log.info("Received request to update payment instruction with ID: {}", id);
        PaymentInstructionDTO updated = paymentInstructionService.updatePaymentInstruction(id, dto);
        return ResponseEntity.ok(updated);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePaymentInstruction(@PathVariable Long id) {
        log.info("Received request to delete payment instruction with ID: {}", id);
        paymentInstructionService.deletePaymentInstruction(id);
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/{id}")
    public ResponseEntity<PaymentInstructionDTO> getPaymentInstructionById(@PathVariable Long id) {
        log.info("Received request to get payment instruction with ID: {}", id);
        PaymentInstructionDTO payment = paymentInstructionService.getPaymentInstructionById(id);
        return ResponseEntity.ok(payment);
    }


    @GetMapping("/by-payer/{payerTaxId}")
    public ResponseEntity<Page<PaymentInstructionDTO>> getPaymentsByPayerTaxId(
            @PathVariable String payerTaxId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("Received request to get payments for payer: {} (page={}, size={})", payerTaxId, page, size);
        Page<PaymentInstructionDTO> payments = paymentInstructionService.getPaymentsByPayerTaxId(payerTaxId, page, size);
        return ResponseEntity.ok(payments);
    }


    @GetMapping("/by-recipient/{recipientEdrpou}")
    public ResponseEntity<Page<PaymentInstructionDTO>> getPaymentsByRecipientEdrpou(
            @PathVariable String recipientEdrpou,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("Received request to get payments for recipient: {} (page={}, size={})", recipientEdrpou, page, size);
        Page<PaymentInstructionDTO> payments = paymentInstructionService.getPaymentsByRecipientEdrpou(recipientEdrpou, page, size);
        return ResponseEntity.ok(payments);
    }


    @GetMapping
    public ResponseEntity<Page<PaymentInstructionDTO>> getAllPaymentInstructions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("Received request to get all payment instructions (page={}, size={})", page, size);
        Page<PaymentInstructionDTO> payments = paymentInstructionService.getAllPaymentInstructions(page, size);
        return ResponseEntity.ok(payments);
    }
}
