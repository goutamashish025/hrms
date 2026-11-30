package org.example.hrms.dto;

import lombok.*;
import java.time.LocalDateTime;

public class MultiBranchDTOs {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CurrencyRateDTO {
        private Long id;
        private String currencyCode;
        private String currencyName;
        private String symbol;
        private Double exchangeRateToInr;
        private LocalDateTime updatedAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConvertCurrencyRequest {
        private Double amount;
        private String fromCurrency;
        private String toCurrency;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ConvertCurrencyResponse {
        private Double sourceAmount;
        private String fromCurrency;
        private String toCurrency;
        private Double convertedAmount;
        private Double exchangeRateUsed;
    }
}
