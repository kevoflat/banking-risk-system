package com.kelvin.bankingrisksystem.controller;

import com.kelvin.bankingrisksystem.model.LoanApplication;
import com.kelvin.bankingrisksystem.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/loans")
@CrossOrigin(origins = "*")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping("/apply/{customerId}")
    public ResponseEntity<LoanApplication> applyForLoan(
            @PathVariable Long customerId,
            @Valid @RequestBody LoanApplication loan) {
        return ResponseEntity.ok(loanService.applyForLoan(customerId, loan));
    }

    @GetMapping
    public ResponseEntity<List<LoanApplication>> getAllLoans() {
        return ResponseEntity.ok(loanService.getAllLoans());
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<LoanApplication>> getLoansByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(loanService.getLoansByCustomer(customerId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<LoanApplication>> getLoansByStatus(@PathVariable String status) {
        return ResponseEntity.ok(loanService.getLoansByStatus(status));
    }

    @GetMapping("/risk/{riskCategory}")
    public ResponseEntity<List<LoanApplication>> getLoansByRisk(@PathVariable String riskCategory) {
        return ResponseEntity.ok(loanService.getLoansByRisk(riskCategory));
    }
}