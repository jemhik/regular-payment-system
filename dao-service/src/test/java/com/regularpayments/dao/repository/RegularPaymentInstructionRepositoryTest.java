package com.regularpayments.dao.repository;

import com.regularpayments.dao.entity.Recipient;
import com.regularpayments.dao.entity.RegularPaymentInstruction;
import com.regularpayments.dao.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for RegularPaymentInstructionRepository
 */
@DataJpaTest
class RegularPaymentInstructionRepositoryTest {

    @Autowired
    private RegularPaymentInstructionRepository paymentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RecipientRepository recipientRepository;

    private User testUser;
    private Recipient testRecipient;

    @BeforeEach
    void setUp() {
        // Create test user
        testUser = new User();
        testUser.setFullName("John Doe");
        testUser.setTaxId("1234567890");
        testUser.setCardNumber("1234567812345678");
        testUser = userRepository.save(testUser);

        // Create test recipient
        testRecipient = new Recipient();
        testRecipient.setAccount("UA123456789012345678901234567");
        testRecipient.setMfo("123456");
        testRecipient.setEdrpou("12345678");
        testRecipient.setName("ABC Company");
        testRecipient = recipientRepository.save(testRecipient);
    }

    @Test
    void testSavePaymentInstruction() {
        // Given
        RegularPaymentInstruction payment = createPaymentInstruction();

        // When
        RegularPaymentInstruction saved = paymentRepository.save(payment);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getPayer().getTaxId()).isEqualTo("1234567890");
        assertThat(saved.getRecipient().getEdrpou()).isEqualTo("12345678");
        assertThat(saved.getAmount()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    @Test
    void testFindByPayerTaxId() {
        // Given
        RegularPaymentInstruction payment1 = createPaymentInstruction();
        paymentRepository.save(payment1);

        RegularPaymentInstruction payment2 = createPaymentInstruction();
        payment2.setAmount(new BigDecimal("200.00"));
        paymentRepository.save(payment2);

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<RegularPaymentInstruction> result = paymentRepository.findByPayerTaxId("1234567890", pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    void testFindByRecipientEdrpou() {
        // Given
        RegularPaymentInstruction payment = createPaymentInstruction();
        paymentRepository.save(payment);

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<RegularPaymentInstruction> result = paymentRepository.findByRecipientEdrpou("12345678", pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getRecipient().getName()).isEqualTo("ABC Company");
    }

    @Test
    void testFindAllWithDetails() {
        // Given
        RegularPaymentInstruction payment = createPaymentInstruction();
        paymentRepository.save(payment);

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<RegularPaymentInstruction> result = paymentRepository.findAllWithDetails(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).isNotEmpty();
        assertThat(result.getContent().get(0).getPayer()).isNotNull();
        assertThat(result.getContent().get(0).getRecipient()).isNotNull();
    }

    @Test
    void testPagination() {
        // Given - create 5 payment instructions
        for (int i = 0; i < 5; i++) {
            RegularPaymentInstruction payment = createPaymentInstruction();
            payment.setAmount(new BigDecimal("100.00").add(new BigDecimal(i)));
            paymentRepository.save(payment);
        }

        Pageable pageable = PageRequest.of(0, 2);

        // When
        Page<RegularPaymentInstruction> firstPage = paymentRepository.findAllWithDetails(pageable);

        // Then
        assertThat(firstPage.getContent()).hasSize(2);
        assertThat(firstPage.getTotalElements()).isEqualTo(5);
        assertThat(firstPage.getTotalPages()).isEqualTo(3);
        assertThat(firstPage.hasNext()).isTrue();
    }

    @Test
    void testDeletePaymentInstruction() {
        // Given
        RegularPaymentInstruction payment = createPaymentInstruction();
        RegularPaymentInstruction saved = paymentRepository.save(payment);
        Long id = saved.getId();

        // When
        paymentRepository.deleteById(id);

        // Then
        assertThat(paymentRepository.findById(id)).isEmpty();
    }

    private RegularPaymentInstruction createPaymentInstruction() {
        RegularPaymentInstruction payment = new RegularPaymentInstruction();
        payment.setPayer(testUser);
        payment.setRecipient(testRecipient);
        payment.setDebitPeriodValue(5);
        payment.setDebitPeriodUnit(RegularPaymentInstruction.DebitPeriodUnit.MINUTES);
        payment.setAmount(new BigDecimal("100.00"));
        return payment;
    }
}
