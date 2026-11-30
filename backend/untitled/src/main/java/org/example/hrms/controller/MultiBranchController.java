package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.MultiBranchDTOs.*;
import org.example.hrms.service.MultiBranchService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/branches")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class MultiBranchController {

    private final MultiBranchService multiBranchService;

    // 1. Get Global Currency Exchange Rates (All employees)
    @GetMapping("/currencies")
    public ApiResponse<List<CurrencyRateDTO>> getCurrencies() {
        List<CurrencyRateDTO> list = multiBranchService.getAllCurrencyRates();
        return new ApiResponse<>("success", "Currency rates retrieved", list);
    }

    // 2. Real-time Multi-Currency Converter
    @PostMapping("/convert")
    public ApiResponse<ConvertCurrencyResponse> convertCurrency(@RequestBody ConvertCurrencyRequest request) {
        ConvertCurrencyResponse res = multiBranchService.convert(request);
        return new ApiResponse<>("success", "Currency converted", res);
    }
}
