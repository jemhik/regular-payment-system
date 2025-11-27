package com.regularpayments.dao.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.regularpayments.dao.dto.TransactionDTO;
import com.regularpayments.dao.entity.Transaction;
import com.regularpayments.dao.mapper.TransactionMapper;
import com.regularpayments.dao.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit tests for TransactionController
 */
@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TransactionRepository repository;

    @MockBean
    private TransactionMapper mapper;

    @Test
    void testCreateTransaction_Success() throws Exception {
        // Given
        TransactionDTO dto = createTransactionDTO();
        Transaction entity = createTransactionEntity();

        when(mapper.toEntity(any(TransactionDTO.class))).thenReturn(entity);
        when(repository.save(any(Transaction.class))).thenReturn(entity);
        when(mapper.toDTO(any(Transaction.class))).thenReturn(dto);

        // When & Then
        mockMvc.perform(post("/api/dao/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.paymentInstructionId").value(100))
                .andExpect(jsonPath("$.amount").value(250.50));
    }

    @Test
    void testCreateTransaction_ValidationError() throws Exception {
        // Given - invalid DTO without required fields
        TransactionDTO dto = new TransactionDTO();
        dto.setId(null);
        dto.setPaymentInstructionId(null); // Required field missing
        dto.setAmount(null); // Required field missing

        // When & Then
        mockMvc.perform(post("/api/dao/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetTransactionById_Success() throws Exception {
        // Given
        Transaction entity = createTransactionEntity();
        TransactionDTO dto = createTransactionDTO();

        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);

        // When & Then
        mockMvc.perform(get("/api/dao/transactions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.paymentInstructionId").value(100));
    }

    @Test
    void testGetTransactionById_NotFound() throws Exception {
        // Given
        when(repository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/dao/transactions/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdateTransaction_Success() throws Exception {
        // Given
        TransactionDTO dto = createTransactionDTO();
        dto.setStatus(Transaction.TransactionStatus.S); // Update to reversed

        Transaction entity = createTransactionEntity();

        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(repository.save(any(Transaction.class))).thenReturn(entity);
        when(mapper.toDTO(any(Transaction.class))).thenReturn(dto);

        // When & Then
        mockMvc.perform(put("/api/dao/transactions/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("S"));
    }

    @Test
    void testUpdateTransaction_NotFound() throws Exception {
        // Given
        TransactionDTO dto = createTransactionDTO();
        when(repository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(put("/api/dao/transactions/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteTransaction_Success() throws Exception {
        // Given
        when(repository.existsById(1L)).thenReturn(true);

        // When & Then
        mockMvc.perform(delete("/api/dao/transactions/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testDeleteTransaction_NotFound() throws Exception {
        // Given
        when(repository.existsById(999L)).thenReturn(false);

        // When & Then
        mockMvc.perform(delete("/api/dao/transactions/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetTransactionsByPaymentInstructionId() throws Exception {
        // Given
        Transaction entity = createTransactionEntity();
        TransactionDTO dto = createTransactionDTO();
        Page<Transaction> page = new PageImpl<>(Arrays.asList(entity));

        when(repository.findByPaymentInstructionId(eq(100L), any(PageRequest.class))).thenReturn(page);
        when(mapper.toDTO(any(Transaction.class))).thenReturn(dto);

        // When & Then
        mockMvc.perform(get("/api/dao/transactions/by-payment/100")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].paymentInstructionId").value(100));
    }

    @Test
    void testGetLatestTransactionByPaymentInstructionId_Success() throws Exception {
        // Given
        Transaction entity = createTransactionEntity();
        TransactionDTO dto = createTransactionDTO();

        when(repository.findLatestByPaymentInstructionId(100L)).thenReturn(Optional.of(entity));
        when(mapper.toDTO(entity)).thenReturn(dto);

        // When & Then
        mockMvc.perform(get("/api/dao/transactions/latest-by-payment/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void testGetLatestTransactionByPaymentInstructionId_NotFound() throws Exception {
        // Given
        when(repository.findLatestByPaymentInstructionId(999L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/dao/transactions/latest-by-payment/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGetAllTransactions() throws Exception {
        // Given
        Transaction entity = createTransactionEntity();
        TransactionDTO dto = createTransactionDTO();
        Page<Transaction> page = new PageImpl<>(Arrays.asList(entity));

        when(repository.findAll(any(PageRequest.class))).thenReturn(page);
        when(mapper.toDTO(any(Transaction.class))).thenReturn(dto);

        // When & Then
        mockMvc.perform(get("/api/dao/transactions")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    private TransactionDTO createTransactionDTO() {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(1L);
        dto.setPaymentInstructionId(100L);
        dto.setTransactionDateTime(LocalDateTime.of(2025, 11, 25, 18, 0));
        dto.setAmount(new BigDecimal("250.50"));
        dto.setStatus(Transaction.TransactionStatus.A);
        return dto;
    }

    private Transaction createTransactionEntity() {
        Transaction entity = new Transaction();
        entity.setId(1L);
        entity.setPaymentInstructionId(100L);
        entity.setTransactionDateTime(LocalDateTime.of(2025, 11, 25, 18, 0));
        entity.setAmount(new BigDecimal("250.50"));
        entity.setStatus(Transaction.TransactionStatus.A);
        return entity;
    }
}
