package com.regularpayments.regulatory.client;

import com.regularpayments.regulatory.dto.PaymentInstructionDTO;
import com.regularpayments.regulatory.dto.RestResponsePage;
import com.regularpayments.regulatory.dto.TransactionDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;

@Component
public class BusinessLogicClient {

    private final WebClient webClient;

    public BusinessLogicClient(WebClient.Builder webClientBuilder,
                               @Value("${business.logic.service.url}") String businessLogicServiceUrl) {
        this.webClient = webClientBuilder.baseUrl(businessLogicServiceUrl).build();
    }

    public List<PaymentInstructionDTO> getAllPaymentInstructions() {
        List<PaymentInstructionDTO> allPayments = new ArrayList<>();
        int page = 0;
        RestResponsePage<PaymentInstructionDTO> currentPage;

        do {
            int finalPage = page;
            currentPage = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/business/payments")
                            .queryParam("page", finalPage)
                            .queryParam("size", 100)
                            .build())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<RestResponsePage<PaymentInstructionDTO>>() {})
                    .block();

            if (currentPage != null && currentPage.hasContent()) {
                allPayments.addAll(currentPage.getContent());
                page++;
            }
        } while (currentPage != null && currentPage.hasNext());

        return allPayments;
    }

    public TransactionDTO processPaymentWriteOff(Long paymentInstructionId) {
        return webClient.post()
                .uri("/api/business/transactions/write-off/{paymentInstructionId}", paymentInstructionId)
                .retrieve()
                .bodyToMono(TransactionDTO.class)
                .block();
    }
}
