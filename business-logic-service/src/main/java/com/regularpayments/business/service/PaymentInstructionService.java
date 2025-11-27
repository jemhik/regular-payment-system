package com.regularpayments.business.service;

import com.regularpayments.business.client.PaymentInstructionClient;
import com.regularpayments.business.dto.PaymentInstructionDTO;
import com.regularpayments.business.exception.PaymentNotFoundException;
import com.regularpayments.business.exception.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentInstructionService {

    private final PaymentInstructionClient paymentInstructionClient;


    public PaymentInstructionDTO createPaymentInstruction(PaymentInstructionDTO dto) {
        log.info("Creating payment instruction for payer: {}", dto.getPayerTaxId());

        validatePaymentInstruction(dto);

        PaymentInstructionDTO result = paymentInstructionClient.createPaymentInstruction(dto);

        if (result != null) {
            log.info("Payment instruction created successfully with ID: {}", result.getId());
            return result;
        }

        throw new RuntimeException("Failed to create payment instruction");
    }


    public PaymentInstructionDTO updatePaymentInstruction(Long id, PaymentInstructionDTO dto) {
        log.info("Updating payment instruction with ID: {}", id);

        validatePaymentInstruction(dto);

        PaymentInstructionDTO result = paymentInstructionClient.updatePaymentInstruction(id, dto);

        if (result != null) {
            log.info("Payment instruction updated successfully with ID: {}", id);
            return result;
        }

        throw new PaymentNotFoundException("Payment instruction not found with ID: " + id);
    }


    public void deletePaymentInstruction(Long id) {
        log.info("Deleting payment instruction with ID: {}", id);

        paymentInstructionClient.deletePaymentInstruction(id);

        log.info("Payment instruction deleted successfully with ID: {}", id);
    }


    public PaymentInstructionDTO getPaymentInstructionById(Long id) {
        log.info("Retrieving payment instruction with ID: {}", id);

        PaymentInstructionDTO result = paymentInstructionClient.getPaymentInstructionById(id);

        if (result != null) {
            return result;
        }

        throw new PaymentNotFoundException("Payment instruction not found with ID: " + id);
    }


    public Page<PaymentInstructionDTO> getPaymentsByPayerTaxId(String payerTaxId, int page, int size) {
        log.info("Retrieving payments for payer: {} (page={}, size={})", payerTaxId, page, size);

        return paymentInstructionClient.getPaymentInstructionsByPayerTaxId(payerTaxId, page, size);
    }


    public Page<PaymentInstructionDTO> getPaymentsByRecipientEdrpou(String recipientEdrpou, int page, int size) {
        log.info("Retrieving payments for recipient: {} (page={}, size={})", recipientEdrpou, page, size);

        return paymentInstructionClient.getPaymentInstructionsByRecipientEdrpou(recipientEdrpou, page, size);
    }


    public Page<PaymentInstructionDTO> getAllPaymentInstructions(int page, int size) {
        log.info("Retrieving all payment instructions (page={}, size={})", page, size);

        return paymentInstructionClient.getAllPaymentInstructions(page, size);
    }


    private void validatePaymentInstruction(PaymentInstructionDTO dto) {
        if (dto.getPayerFullName() == null || dto.getPayerFullName().trim().isEmpty()) {
            throw new ValidationException("Payer full name is required");
        }

        if (dto.getPayerTaxId() == null || dto.getPayerTaxId().trim().isEmpty()) {
            throw new ValidationException("Payer tax ID is required");
        }

        if (dto.getPayerCardNumber() == null || dto.getPayerCardNumber().trim().isEmpty()) {
            throw new ValidationException("Payer card number is required");
        }

        if (dto.getRecipientAccount() == null || dto.getRecipientAccount().trim().isEmpty()) {
            throw new ValidationException("Recipient account is required");
        }

        if (dto.getRecipientMfo() == null || dto.getRecipientMfo().trim().isEmpty()) {
            throw new ValidationException("Recipient MFO is required");
        }

        if (dto.getRecipientEdrpou() == null || dto.getRecipientEdrpou().trim().isEmpty()) {
            throw new ValidationException("Recipient EDRPOU is required");
        }

        if (dto.getRecipientName() == null || dto.getRecipientName().trim().isEmpty()) {
            throw new ValidationException("Recipient name is required");
        }

        if (dto.getDebitPeriodValue() == null || dto.getDebitPeriodValue() <= 0) {
            throw new ValidationException("Debit period value must be greater than zero");
        }

        if (dto.getDebitPeriodUnit() == null) {
            throw new ValidationException("Debit period unit is required");
        }

        if (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Amount must be greater than zero");
        }
    }
}