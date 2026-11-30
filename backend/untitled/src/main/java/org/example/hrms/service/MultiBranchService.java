package org.example.hrms.service;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hrms.dto.MultiBranchDTOs.*;
import org.example.hrms.model.CurrencyRate;
import org.example.hrms.repository.CurrencyRateRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MultiBranchService {

    private final CurrencyRateRepository currencyRepository;

    public List<CurrencyRateDTO> getAllCurrencyRates() {
        return currencyRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public ConvertCurrencyResponse convert(ConvertCurrencyRequest req) {
        String from = req.getFromCurrency() != null ? req.getFromCurrency().toUpperCase() : "INR";
        String to = req.getToCurrency() != null ? req.getToCurrency().toUpperCase() : "USD";
        double amount = req.getAmount() != null ? req.getAmount() : 0.0;

        CurrencyRate rateFrom = currencyRepository.findByCurrencyCode(from)
                .orElse(CurrencyRate.builder().currencyCode(from).exchangeRateToInr(1.0).build());
        CurrencyRate rateTo = currencyRepository.findByCurrencyCode(to)
                .orElse(CurrencyRate.builder().currencyCode(to).exchangeRateToInr(1.0).build());

        // Convert from source to INR, then INR to target
        double amountInInr = amount * rateFrom.getExchangeRateToInr();
        double converted = amountInInr / rateTo.getExchangeRateToInr();
        double effectiveRate = rateFrom.getExchangeRateToInr() / rateTo.getExchangeRateToInr();

        return ConvertCurrencyResponse.builder()
                .sourceAmount(amount)
                .fromCurrency(from)
                .toCurrency(to)
                .convertedAmount(Math.round(converted * 100.0) / 100.0)
                .exchangeRateUsed(Math.round(effectiveRate * 10000.0) / 10000.0)
                .build();
    }

    @PostConstruct
    public void seedCurrencies() {
        if (currencyRepository.count() > 0) return;

        List<CurrencyRate> rates = List.of(
                CurrencyRate.builder().currencyCode("INR").currencyName("Indian Rupee").symbol("₹").exchangeRateToInr(1.00).build(),
                CurrencyRate.builder().currencyCode("USD").currencyName("US Dollar").symbol("$").exchangeRateToInr(84.50).build(),
                CurrencyRate.builder().currencyCode("EUR").currencyName("Euro").symbol("€").exchangeRateToInr(91.20).build(),
                CurrencyRate.builder().currencyCode("GBP").currencyName("British Pound").symbol("£").exchangeRateToInr(108.40).build()
        );

        currencyRepository.saveAll(rates);
        log.info("Seeded global multi-currency exchange rates.");
    }

    private CurrencyRateDTO mapToDTO(CurrencyRate c) {
        return CurrencyRateDTO.builder()
                .id(c.getId())
                .currencyCode(c.getCurrencyCode())
                .currencyName(c.getCurrencyName())
                .symbol(c.getSymbol())
                .exchangeRateToInr(c.getExchangeRateToInr())
                .updatedAt(c.getUpdatedAt())
                .build();
    }
}
