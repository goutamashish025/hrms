package org.example.hrms.controller;

import lombok.RequiredArgsConstructor;
import org.example.hrms.dto.ApiResponse;
import org.example.hrms.dto.CopilotDTOs.*;
import org.example.hrms.service.CopilotService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/copilot")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class CopilotController {

    private final CopilotService copilotService;

    // 1. Process Natural Language HR Query (All employees / HR)
    @PostMapping("/query")
    public ApiResponse<CopilotQueryResponse> processQuery(@RequestBody(required = false) CopilotQueryRequest request) {
        String query = request != null ? request.getQuery() : "";
        CopilotQueryResponse response = copilotService.processQuery(query);
        return new ApiResponse<>("success", "Copilot response generated", response);
    }
}
