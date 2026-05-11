package com.kelvin.bankingrisksystem.controller;

import com.kelvin.bankingrisksystem.model.Transaction;
import com.kelvin.bankingrisksystem.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/customer/{customerId}")
    public ResponseEntity<Transaction> createTransaction(
            @PathVariable Long customerId,
            @Valid @RequestBody Transaction transaction) {
        return ResponseEntity.ok(transactionService.createTransaction(customerId, transaction));
    }

    @GetMapping
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Transaction>> getByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(transactionService.getTransactionsByCustomer(customerId));
    }

    @GetMapping("/flagged")
    public ResponseEntity<List<Transaction>> getFlagged() {
        return ResponseEntity.ok(transactionService.getFlaggedTransactions());
    }

    @GetMapping("/suspicious")
    public ResponseEntity<List<Transaction>> getSuspicious() {
        return ResponseEntity.ok(transactionService.getSuspiciousTransactions());
    }

    @GetMapping("/high-risk")
    public ResponseEntity<List<Transaction>> getHighRisk(
            @RequestParam(defaultValue = "0.7") Double threshold) {
        return ResponseEntity.ok(transactionService.getHighRiskTransactions(threshold));
    }

    @GetMapping("/fraud-count/{customerId}")
    public ResponseEntity<Long> getFraudCount(@PathVariable Long customerId) {
        return ResponseEntity.ok(transactionService.getFraudCountByCustomer(customerId));
    }
}