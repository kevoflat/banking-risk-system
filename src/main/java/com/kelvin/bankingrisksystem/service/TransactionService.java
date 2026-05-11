package com.kelvin.bankingrisksystem.service;

import com.kelvin.bankingrisksystem.model.Customer;
import com.kelvin.bankingrisksystem.model.Transaction;
import com.kelvin.bankingrisksystem.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class TransactionService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(TransactionService.class);
    private final TransactionRepository transactionRepository;
    private final CustomerService customerService;

    public TransactionService(TransactionRepository transactionRepository, CustomerService customerService) {
        this.transactionRepository = transactionRepository;
        this.customerService = customerService;
    }

    private static final String ML_ENGINE_URL = "http://localhost:8000/score/transaction";

    public Transaction createTransaction(Long customerId, Transaction transaction) {
        Customer customer = customerService.getCustomerById(customerId);
        transaction.setCustomer(customer);
        double fraudScore = callFraudMLEngine(customer, transaction);
        transaction.setFraudScore(fraudScore);
        transaction.setFlagStatus(determineFlagStatus(fraudScore));
        if (!transaction.getFlagStatus().equals("NORMAL")) {
            log.warn("Suspicious transaction detected for customer {} — Score: {}", customerId, fraudScore);
        }
        return transactionRepository.save(transaction);
    }

    public List<Transaction> getAllTransactions() { return transactionRepository.findAll(); }
    public List<Transaction> getTransactionsByCustomer(Long customerId) { return transactionRepository.findByCustomerId(customerId); }
    public List<Transaction> getFlaggedTransactions() { return transactionRepository.findByFlagStatus("FRAUDULENT"); }
    public List<Transaction> getSuspiciousTransactions() { return transactionRepository.findByFlagStatus("SUSPICIOUS"); }
    public List<Transaction> getHighRiskTransactions(Double threshold) { return transactionRepository.findHighRiskTransactions(threshold); }
    public Long getFraudCountByCustomer(Long customerId) { return transactionRepository.countFraudulentByCustomer(customerId); }

    private double callFraudMLEngine(Customer customer, Transaction transaction) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            Map<String, Object> payload = new HashMap<>();
            payload.put("amount", transaction.getAmount());
            payload.put("type", transaction.getType());
            payload.put("credit_score", customer.getCreditScore());
            payload.put("monthly_income", customer.getMonthlyIncome());
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(ML_ENGINE_URL, request, Map.class);
            if (response.getBody() != null) {
                return ((Number) response.getBody().get("fraud_score")).doubleValue();
            }
        } catch (Exception e) {
            log.warn("ML engine unavailable, using rule-based scoring: {}", e.getMessage());
        }
        return ruleBasedFraudScore(customer, transaction);
    }

    private double ruleBasedFraudScore(Customer customer, Transaction transaction) {
        double score = 0.1;
        if (customer.getMonthlyIncome() != null && customer.getMonthlyIncome() > 0) {
            double ratio = transaction.getAmount() / customer.getMonthlyIncome();
            if (ratio > 5) score += 0.5;
            else if (ratio > 2) score += 0.3;
            else if (ratio > 1) score += 0.1;
        }
        if (transaction.getAmount() > 500000) score += 0.3;
        else if (transaction.getAmount() > 100000) score += 0.15;
        return Math.min(1.0, score);
    }

    private String determineFlagStatus(double fraudScore) {
        if (fraudScore > 0.7) return "FRAUDULENT";
        else if (fraudScore > 0.4) return "SUSPICIOUS";
        else return "NORMAL";
    }
}