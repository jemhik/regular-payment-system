package com.regularpayments.regulatory.scheduler;

import com.regularpayments.regulatory.client.BusinessLogicClient;
import com.regularpayments.regulatory.dto.PaymentInstructionDTO;
import com.regularpayments.regulatory.dto.TransactionDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentWriteOffScheduler {

    private final BusinessLogicClient businessLogicClient;


    @Scheduled(cron = "${regulatory.scheduler.cron}")
    public void processScheduledWriteOffs() {
        log.info("=== Starting payment write-off cycle ===");

        try {
            List<PaymentInstructionDTO> payments = businessLogicClient.getAllPaymentInstructions();

            if (payments == null || payments.isEmpty()) {
                log.info("No payment instructions found to process");
                return;
            }

            log.info("Found {} payment instructions to process", payments.size());

            int successCount = 0;
            int skipCount = 0;
            int errorCount = 0;

            for (PaymentInstructionDTO payment : payments) {
                try {
                    log.debug("Processing payment instruction ID: {} for payer: {}",
                            payment.getId(), payment.getPayerTaxId());

                    TransactionDTO transaction = businessLogicClient.processPaymentWriteOff(payment.getId());

                    if (transaction != null) {
                        log.info("Write-off successful for payment ID: {}, transaction ID: {}",
                                payment.getId(), transaction.getId());
                        successCount++;
                    }

                } catch (Exception e) {
                    if (e.getMessage() != null && e.getMessage().contains("not due yet")) {
                        log.debug("Write-off not due for payment ID: {}", payment.getId());
                        skipCount++;
                    } else {
                        log.error("Error processing payment ID: {} - {}", payment.getId(), e.getMessage());
                        errorCount++;
                    }
                }
            }

            log.info("=== Write-off cycle completed: {} successful, {} skipped, {} errors ===",
                    successCount, skipCount, errorCount);

        } catch (Exception e) {
            log.error("Error during write-off cycle: {}", e.getMessage(), e);
        }
    }
}