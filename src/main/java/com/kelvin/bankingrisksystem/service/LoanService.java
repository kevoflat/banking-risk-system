package com.kelvin.bankingrisksystem.service;

import com.kelvin.bankingrisksystem.model.Customer;
import com.kelvin.bankingrisksystem.model.LoanApplication;
import com.kelvin.bankingrisksystem.repository.LoanApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class LoanService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(LoanService.class);
    private final LoanApplicationRepository loanRepository;
    private final CustomerService customerService;

    public LoanService(LoanApplicationRepository loanRepository, CustomerService customerService) {
        this.loanRepository = loanRepository;
        this.customerService = customerService;
    }

    private static final String ML_ENGINE_URL = "http://localhost:8000/score/loan";

    public LoanApplication applyForLoan(Long customerId, LoanApplication loan) {
        Customer customer = customerService.getCustomerById(customerId);
        loan.setCustomer(customer);
        double riskScore = callMLEngine(customer, loan);
        loan.setRiskScore(riskScore);
        loan.setRiskCategory(determineRiskCategory(riskScore));
        String decision = makeDecision(riskScore, customer.getCreditScore());
        loan.setStatus(decision);
        loan.setDecidedAt(LocalDateTime.now());
        loan.setInterestRate(assignInterestRate(riskScore));
        loan.setMonthlyRepayment(
                calculateMonthlyRepayment(loan.getLoanAmount(),
                        loan.getInterestRate(), loan.getTermMonths())
        );
        log.info("Loan application for customer {} — Risk: {} Decision: {}",
                customerId, loan.getRiskCategory(), decision);
        return loanRepository.save(loan);
    }

    public List<LoanApplication> getAllLoans() { return loanRepository.findAll(); }
    public List<LoanApplication> getLoansByCustomer(Long customerId) { return loanRepository.findByCustomerId(customerId); }
    public List<LoanApplication> getLoansByStatus(String status) { return loanRepository.findByStatus(status); }
    public List<LoanApplication> getLoansByRisk(String riskCategory) { return loanRepository.findByRiskCategory(riskCategory); }

    private double callMLEngine(Customer customer, LoanApplication loan) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            Map<String, Object> payload = new HashMap<>();
            payload.put("monthly_income", customer.getMonthlyIncome());
            payload.put("existing_debt", customer.getExistingDebt());
            payload.put("credit_score", customer.getCreditScore());
            payload.put("loan_amount", loan.getLoanAmount());
            payload.put("term_months", loan.getTermMonths());
            payload.put("debt_to_income", customer.getExistingDebt() / customer.getMonthlyIncome());
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(ML_ENGINE_URL, request, Map.class);
            if (response.getBody() != null) {
                return ((Number) response.getBody().get("risk_score")).doubleValue();
            }
        } catch (Exception e) {
            log.warn("ML engine unavailable, using rule-based scoring: {}", e.getMessage());
        }
        return ruleBasedScore(customer, loan);
    }

    private double ruleBasedScore(Customer customer, LoanApplication loan) {
        double score = 0.5;
        if (customer.getCreditScore() != null) {
            score -= (customer.getCreditScore() - 300) / 1100.0;
        }
        if (customer.getMonthlyIncome() != null && customer.getMonthlyIncome() > 0) {
            double dti = loan.getLoanAmount() / (customer.getMonthlyIncome() * loan.getTermMonths());
            score += dti * 0.3;
        }
        return Math.min(1.0, Math.max(0.0, score));
    }

    private String determineRiskCategory(double riskScore) {
        if (riskScore < 0.3) return "LOW";
        else if (riskScore < 0.6) return "MEDIUM";
        else return "HIGH";
    }

    private String makeDecision(double riskScore, Integer creditScore) {
        if (riskScore > 0.7 || (creditScore != null && creditScore < 400)) return "REJECTED";
        else if (riskScore < 0.4 && (creditScore != null && creditScore > 600)) return "APPROVED";
        return "PENDING";
    }

    private double assignInterestRate(double riskScore) {
        if (riskScore < 0.3) return 8.5;
        else if (riskScore < 0.6) return 14.0;
        else return 22.0;
    }

    private double calculateMonthlyRepayment(Double principal, Double annualRate, Integer months) {
        double monthlyRate = annualRate / 100 / 12;
        return (principal * monthlyRate * Math.pow(1 + monthlyRate, months))
                / (Math.pow(1 + monthlyRate, months) - 1);
    }
}