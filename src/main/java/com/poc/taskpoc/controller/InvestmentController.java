package com.poc.taskpoc.controller;

import com.poc.taskpoc.dto.InvestmentRequest;
import com.poc.taskpoc.dto.InvestmentResponse;
import com.poc.taskpoc.service.InvestmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/investment")
class InvestmentController {

    private final InvestmentService investmentService;

    InvestmentController(InvestmentService investmentService) {
        this.investmentService = investmentService;
    }


    @PostMapping
    public ResponseEntity<InvestmentResponse> startInvestment(@RequestBody InvestmentRequest request)
    {
        InvestmentResponse response = investmentService.initiateInvestment(request);
        return ResponseEntity.ok(response);


    }
}
