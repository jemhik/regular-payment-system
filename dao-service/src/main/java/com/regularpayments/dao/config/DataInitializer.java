package com.regularpayments.dao.config;

import com.regularpayments.dao.entity.Recipient;
import com.regularpayments.dao.entity.RegularPaymentInstruction;
import com.regularpayments.dao.entity.Transaction;
import com.regularpayments.dao.entity.User;
import com.regularpayments.dao.repository.RecipientRepository;
import com.regularpayments.dao.repository.RegularPaymentInstructionRepository;
import com.regularpayments.dao.repository.TransactionRepository;
import com.regularpayments.dao.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RecipientRepository recipientRepository;
    private final RegularPaymentInstructionRepository paymentRepository;
    private final TransactionRepository transactionRepository;

    @Override
    public void run(String... args) {
        log.info("=== Starting Data Initialization ===");

        if (userRepository.count() > 0) {
            log.info("Test data already exists. Skipping initialization.");
            return;
        }

        try {
            User user1 = createUser("John Doe", "1234567890", "1234567812345678");
            User user2 = createUser("Jane Smith", "0987654321", "8765432187654321");
            User user3 = createUser("Bob Johnson", "5555555555", "1111222233334444");

            log.info("Created {} test users", 3);

            Recipient recipient1 = createRecipient("UA123456789012345678901234567", "123456", "12345678", "ABC Company Ltd");
            Recipient recipient2 = createRecipient("UA987654321098765432109876543", "654321", "87654321", "XYZ Corporation");
            Recipient recipient3 = createRecipient("UA555555555555555555555555555", "111111", "55555555", "Test Services Inc");

            log.info("Created {} test recipients", 3);

            RegularPaymentInstruction payment1 = createPaymentInstruction(
                    user1, recipient1, 2, RegularPaymentInstruction.DebitPeriodUnit.MINUTES, new BigDecimal("100.00")
            );

            RegularPaymentInstruction payment2 = createPaymentInstruction(
                    user1, recipient2, 5, RegularPaymentInstruction.DebitPeriodUnit.MINUTES, new BigDecimal("250.50")
            );

            RegularPaymentInstruction payment3 = createPaymentInstruction(
                    user2, recipient1, 1, RegularPaymentInstruction.DebitPeriodUnit.HOURS, new BigDecimal("500.00")
            );

            RegularPaymentInstruction payment4 = createPaymentInstruction(
                    user2, recipient3, 1, RegularPaymentInstruction.DebitPeriodUnit.DAYS, new BigDecimal("1000.00")
            );

            RegularPaymentInstruction payment5 = createPaymentInstruction(
                    user3, recipient2, 3, RegularPaymentInstruction.DebitPeriodUnit.MINUTES, new BigDecimal("75.00")
            );

            log.info("Created {} test payment instructions", 5);

            Transaction transaction1 = createTransaction(
                    payment5.getId(),
                    LocalDateTime.now().minusMinutes(5),
                    new BigDecimal("75.00"),
                    Transaction.TransactionStatus.A
            );

            Transaction transaction2 = createTransaction(
                    payment5.getId(),
                    LocalDateTime.now().minusMinutes(2),
                    new BigDecimal("75.00"),
                    Transaction.TransactionStatus.A
            );

            log.info("Created {} initial test transactions", 2);

            log.info("=== Data Initialization Completed Successfully ===");
            log.info("Test Data Summary:");
            log.info("  - Users (Payers): {}", userRepository.count());
            log.info("  - Recipients: {}", recipientRepository.count());
            log.info("  - Payment Instructions: {}", paymentRepository.count());
            log.info("  - Transactions: {}", transactionRepository.count());
            log.info("");
            log.info("Test Payment Instructions:");
            log.info("  - Payment ID {} (John Doe -> ABC Company): Every 2 minutes, $100.00", payment1.getId());
            log.info("  - Payment ID {} (John Doe -> XYZ Corporation): Every 5 minutes, $250.50", payment2.getId());
            log.info("  - Payment ID {} (Jane Smith -> ABC Company): Every 1 hour, $500.00", payment3.getId());
            log.info("  - Payment ID {} (Jane Smith -> Test Services): Every 1 day, $1000.00", payment4.getId());
            log.info("  - Payment ID {} (Bob Johnson -> XYZ Corporation): Every 3 minutes, $75.00 (has recent transactions)", payment5.getId());
            log.info("");
            log.info("You can now test the write-off functionality:");
            log.info("  - Regulatory module will process all payments every 60 seconds");
            log.info("  - Payments 1-4 will trigger write-offs immediately (no previous transactions)");
            log.info("  - Payment 5 will wait until 3 minutes after the last transaction");

        } catch (Exception e) {
            log.error("Error during data initialization: {}", e.getMessage(), e);
        }
    }

    private User createUser(String fullName, String taxId, String cardNumber) {
        User user = new User();
        user.setFullName(fullName);
        user.setTaxId(taxId);
        user.setCardNumber(cardNumber);
        return userRepository.save(user);
    }

    private Recipient createRecipient(String account, String mfo, String edrpou, String name) {
        Recipient recipient = new Recipient();
        recipient.setAccount(account);
        recipient.setMfo(mfo);
        recipient.setEdrpou(edrpou);
        recipient.setName(name);
        return recipientRepository.save(recipient);
    }

    private RegularPaymentInstruction createPaymentInstruction(
            User payer, Recipient recipient, Integer periodValue,
            RegularPaymentInstruction.DebitPeriodUnit periodUnit, BigDecimal amount) {
        RegularPaymentInstruction payment = new RegularPaymentInstruction();
        payment.setPayer(payer);
        payment.setRecipient(recipient);
        payment.setDebitPeriodValue(periodValue);
        payment.setDebitPeriodUnit(periodUnit);
        payment.setAmount(amount);
        return paymentRepository.save(payment);
    }

    private Transaction createTransaction(
            Long paymentInstructionId, LocalDateTime transactionDateTime,
            BigDecimal amount, Transaction.TransactionStatus status) {
        Transaction transaction = new Transaction();
        transaction.setPaymentInstructionId(paymentInstructionId);
        transaction.setTransactionDateTime(transactionDateTime);
        transaction.setAmount(amount);
        transaction.setStatus(status);
        return transactionRepository.save(transaction);
    }
}
