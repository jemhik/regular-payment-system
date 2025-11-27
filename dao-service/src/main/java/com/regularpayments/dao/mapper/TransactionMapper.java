package com.regularpayments.dao.mapper;

import com.regularpayments.dao.dto.TransactionDTO;
import com.regularpayments.dao.entity.Transaction;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {


    public TransactionDTO toDTO(Transaction entity) {
        if (entity == null) {
            return null;
        }

        TransactionDTO dto = new TransactionDTO();
        dto.setId(entity.getId());
        dto.setPaymentInstructionId(entity.getPaymentInstructionId());
        dto.setTransactionDateTime(entity.getTransactionDateTime());
        dto.setAmount(entity.getAmount());
        dto.setStatus(entity.getStatus());
        dto.setCreatedAt(entity.getCreatedAt());

        return dto;
    }


    public Transaction toEntity(TransactionDTO dto) {
        if (dto == null) {
            return null;
        }

        Transaction entity = new Transaction();
        entity.setId(dto.getId());
        entity.setPaymentInstructionId(dto.getPaymentInstructionId());
        entity.setTransactionDateTime(dto.getTransactionDateTime());
        entity.setAmount(dto.getAmount());
        entity.setStatus(dto.getStatus());

        return entity;
    }


    public void updateEntityFromDTO(TransactionDTO dto, Transaction entity) {
        entity.setPaymentInstructionId(dto.getPaymentInstructionId());
        entity.setTransactionDateTime(dto.getTransactionDateTime());
        entity.setAmount(dto.getAmount());
        entity.setStatus(dto.getStatus());
    }
}
