package com.regularpayments.business.client;

import com.regularpayments.business.dto.PaymentInstructionDTO;
import com.regularpayments.business.dto.RestResponsePage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class PaymentInstructionClient {

    private final WebClient webClient;

    public PaymentInstructionClient(WebClient.Builder webClientBuilder,
                                    @Value("${dao.service.url}") String daoServiceUrl) {
        this.webClient = webClientBuilder.baseUrl(daoServiceUrl).build();
    }

    public PaymentInstructionDTO createPaymentInstruction(PaymentInstructionDTO dto) {
        return webClient.post()
                .uri("/api/dao/payments")
                .bodyValue(dto)
                .retrieve()
                .bodyToMono(PaymentInstructionDTO.class)
                .block();
    }

    public PaymentInstructionDTO updatePaymentInstruction(Long id, PaymentInstructionDTO dto) {
        return webClient.put()
                .uri("/api/dao/payments/{id}", id)
                .bodyValue(dto)
                .retrieve()
                .bodyToMono(PaymentInstructionDTO.class)
                .block();
    }

    public void deletePaymentInstruction(Long id) {
        webClient.delete()
                .uri("/api/dao/payments/{id}", id)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    public PaymentInstructionDTO getPaymentInstructionById(Long id) {
        return webClient.get()
                .uri("/api/dao/payments/{id}", id)
                .retrieve()
                .bodyToMono(PaymentInstructionDTO.class)
                .block();
    }

    public Page<PaymentInstructionDTO> getPaymentInstructionsByPayerTaxId(String payerTaxId, int page, int size) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/dao/payments/by-payer/{payerTaxId}")
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .build(payerTaxId))
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<RestResponsePage<PaymentInstructionDTO>>() {})
                .block();
    }

    public Page<PaymentInstructionDTO> getPaymentInstructionsByRecipientEdrpou(String recipientEdrpou, int page, int size) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/dao/payments/by-recipient/{recipientEdrpou}")
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .build(recipientEdrpou))
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<RestResponsePage<PaymentInstructionDTO>>() {})
                .block();
    }

    public Page<PaymentInstructionDTO> getAllPaymentInstructions(int page, int size) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/dao/payments")
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<RestResponsePage<PaymentInstructionDTO>>() {})
                .block();
    }
}
