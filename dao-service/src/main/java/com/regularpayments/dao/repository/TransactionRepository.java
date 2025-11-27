package com.regularpayments.dao.repository;

import com.regularpayments.dao.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {


    Page<Transaction> findByPaymentInstructionId(Long paymentInstructionId, Pageable pageable);

    @Query("SELECT t FROM Transaction t WHERE t.paymentInstructionId = :paymentInstructionId " +
            "ORDER BY t.transactionDateTime DESC LIMIT 1")
    Optional<Transaction> findLatestByPaymentInstructionId(Long paymentInstructionId);
}
