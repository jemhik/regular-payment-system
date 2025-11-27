package com.regularpayments.dao.repository;

import com.regularpayments.dao.entity.RegularPaymentInstruction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


@Repository
public interface RegularPaymentInstructionRepository extends JpaRepository<RegularPaymentInstruction, Long> {

    @Query("SELECT p FROM RegularPaymentInstruction p JOIN FETCH p.payer u WHERE u.taxId = :payerTaxId")
    Page<RegularPaymentInstruction> findByPayerTaxId(@Param("payerTaxId") String payerTaxId, Pageable pageable);

    @Query("SELECT p FROM RegularPaymentInstruction p JOIN FETCH p.recipient r WHERE r.edrpou = :recipientEdrpou")
    Page<RegularPaymentInstruction> findByRecipientEdrpou(@Param("recipientEdrpou") String recipientEdrpou, Pageable pageable);

    @Query("SELECT p FROM RegularPaymentInstruction p JOIN FETCH p.payer JOIN FETCH p.recipient")
    Page<RegularPaymentInstruction> findAllWithDetails(Pageable pageable);
}
