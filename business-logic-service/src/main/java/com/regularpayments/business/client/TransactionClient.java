package com.regularpayments.business.client;

import com.regularpayments.business.dto.RestResponsePage;
import com.regularpayments.business.dto.TransactionDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class TransactionClient {

    private final WebClient webClient;

    public TransactionClient(WebClient.Builder webClientBuilder,
                             @Value("${dao.service.url}") String daoServiceUrl) {
        this.webClient = webClientBuilder.baseUrl(daoServiceUrl).build();
    }

    public TransactionDTO createTransaction(TransactionDTO dto) {
        return webClient.post()
                .uri("/api/dao/transactions")
                .bodyValue(dto)
                .retrieve()
                .bodyToMono(TransactionDTO.class)
                .block();
    }

    public TransactionDTO updateTransaction(Long id, TransactionDTO dto) {
        return webClient.put()
                .uri("/api/dao/transactions/{id}", id)
                .bodyValue(dto)
                .retrieve()
                .bodyToMono(TransactionDTO.class)
                .block();
    }

    public void deleteTransaction(Long id) {
        webClient.delete()
                .uri("/api/dao/transactions/{id}", id)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    public TransactionDTO getTransactionById(Long id) {
        return webClient.get()
                .uri("/api/dao/transactions/{id}", id)
                .retrieve()
                .bodyToMono(TransactionDTO.class)
                .block();
    }

    public Page<TransactionDTO> getTransactionsByPaymentInstructionId(Long paymentInstructionId, int page, int size) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/dao/transactions/by-payment/{paymentInstructionId}")
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .build(paymentInstructionId))
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<RestResponsePage<TransactionDTO>>() {})
                .block();
    }

    public Page<TransactionDTO> getAllTransactions(int page, int size) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/dao/transactions")
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<RestResponsePage<TransactionDTO>>() {})
                .block();
    }
}
