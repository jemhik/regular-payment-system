package com.regularpayments.dao.mapper;

import com.regularpayments.dao.dto.PaymentInstructionDTO;
import com.regularpayments.dao.entity.Recipient;
import com.regularpayments.dao.entity.RegularPaymentInstruction;
import com.regularpayments.dao.entity.User;
import com.regularpayments.dao.repository.RecipientRepository;
import com.regularpayments.dao.repository.UserRepository;
import com.regularpayments.dao.validator.EdrpouValidator;
import com.regularpayments.dao.validator.RnokppValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class RegularPaymentInstructionMapper {

    private final UserRepository userRepository;
    private final RecipientRepository recipientRepository;
    private final RnokppValidator rnokppValidator;
    private final EdrpouValidator edrpouValidator;


    public PaymentInstructionDTO toDTO(RegularPaymentInstruction entity) {
        if (entity == null) {
            return null;
        }

        PaymentInstructionDTO dto = new PaymentInstructionDTO();
        dto.setId(entity.getId());

        if (entity.getPayer() != null) {
            dto.setPayerFullName(entity.getPayer().getFullName());
            dto.setPayerTaxId(entity.getPayer().getTaxId());
            dto.setPayerCardNumber(entity.getPayer().getCardNumber());
        }

        if (entity.getRecipient() != null) {
            dto.setRecipientAccount(entity.getRecipient().getAccount());
            dto.setRecipientMfo(entity.getRecipient().getMfo());
            dto.setRecipientEdrpou(entity.getRecipient().getEdrpou());
            dto.setRecipientName(entity.getRecipient().getName());
        }

        dto.setDebitPeriodValue(entity.getDebitPeriodValue());
        dto.setDebitPeriodUnit(entity.getDebitPeriodUnit());
        dto.setAmount(entity.getAmount());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        return dto;
    }


    public RegularPaymentInstruction toEntity(PaymentInstructionDTO dto) {
        if (dto == null) {
            return null;
        }

        rnokppValidator.validate(dto.getPayerTaxId());

        edrpouValidator.validate(dto.getRecipientEdrpou());

        RegularPaymentInstruction entity = new RegularPaymentInstruction();
        entity.setId(dto.getId());

        User user = userRepository.findByTaxId(dto.getPayerTaxId())
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setFullName(dto.getPayerFullName());
                    newUser.setTaxId(dto.getPayerTaxId());
                    newUser.setCardNumber(dto.getPayerCardNumber());
                    return userRepository.save(newUser);
                });
        entity.setPayer(user);

        Recipient recipient = recipientRepository.findByEdrpou(dto.getRecipientEdrpou())
                .orElseGet(() -> {
                    Recipient newRecipient = new Recipient();
                    newRecipient.setAccount(dto.getRecipientAccount());
                    newRecipient.setMfo(dto.getRecipientMfo());
                    newRecipient.setEdrpou(dto.getRecipientEdrpou());
                    newRecipient.setName(dto.getRecipientName());
                    return recipientRepository.save(newRecipient);
                });
        entity.setRecipient(recipient);

        entity.setDebitPeriodValue(dto.getDebitPeriodValue());
        entity.setDebitPeriodUnit(dto.getDebitPeriodUnit());
        entity.setAmount(dto.getAmount());

        return entity;
    }


    public void updateEntityFromDTO(PaymentInstructionDTO dto, RegularPaymentInstruction entity) {
        rnokppValidator.validate(dto.getPayerTaxId());

        edrpouValidator.validate(dto.getRecipientEdrpou());

        if (!entity.getPayer().getTaxId().equals(dto.getPayerTaxId())) {
            User user = userRepository.findByTaxId(dto.getPayerTaxId())
                    .orElseGet(() -> {
                        User newUser = new User();
                        newUser.setFullName(dto.getPayerFullName());
                        newUser.setTaxId(dto.getPayerTaxId());
                        newUser.setCardNumber(dto.getPayerCardNumber());
                        return userRepository.save(newUser);
                    });
            entity.setPayer(user);
        } else {
            entity.getPayer().setFullName(dto.getPayerFullName());
            entity.getPayer().setCardNumber(dto.getPayerCardNumber());
        }

        if (!entity.getRecipient().getEdrpou().equals(dto.getRecipientEdrpou())) {
            Recipient recipient = recipientRepository.findByEdrpou(dto.getRecipientEdrpou())
                    .orElseGet(() -> {
                        Recipient newRecipient = new Recipient();
                        newRecipient.setAccount(dto.getRecipientAccount());
                        newRecipient.setMfo(dto.getRecipientMfo());
                        newRecipient.setEdrpou(dto.getRecipientEdrpou());
                        newRecipient.setName(dto.getRecipientName());
                        return recipientRepository.save(newRecipient);
                    });
            entity.setRecipient(recipient);
        } else {
            entity.getRecipient().setAccount(dto.getRecipientAccount());
            entity.getRecipient().setMfo(dto.getRecipientMfo());
            entity.getRecipient().setName(dto.getRecipientName());
        }

        entity.setDebitPeriodValue(dto.getDebitPeriodValue());
        entity.setDebitPeriodUnit(dto.getDebitPeriodUnit());
        entity.setAmount(dto.getAmount());
    }
}
