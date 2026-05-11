package com.kelvin.bankingrisksystem.service;

import com.kelvin.bankingrisksystem.model.Customer;
import com.kelvin.bankingrisksystem.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CustomerService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CustomerService.class);
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer createCustomer(Customer customer) {
        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new RuntimeException("Email already exists: " + customer.getEmail());
        }
        if (customerRepository.existsByNationalId(customer.getNationalId())) {
            throw new RuntimeException("National ID already exists: " + customer.getNationalId());
        }
        int creditScore = calculateCreditScore(customer);
        customer.setCreditScore(creditScore);
        customer.setRiskLevel(determineRiskLevel(creditScore));
        log.info("Creating customer: {} {}", customer.getFirstName(), customer.getLastName());
        return customerRepository.save(customer);
    }

    public List<Customer> getAllCustomers() { return customerRepository.findAll(); }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found: " + id));
    }

    public Customer updateCustomer(Long id, Customer updated) {
        Customer existing = getCustomerById(id);
        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setPhoneNumber(updated.getPhoneNumber());
        existing.setMonthlyIncome(updated.getMonthlyIncome());
        existing.setExistingDebt(updated.getExistingDebt());
        int creditScore = calculateCreditScore(existing);
        existing.setCreditScore(creditScore);
        existing.setRiskLevel(determineRiskLevel(creditScore));
        return customerRepository.save(existing);
    }

    public void deleteCustomer(Long id) { customerRepository.deleteById(id); }

    public List<Customer> getCustomersByRisk(String riskLevel) {
        return customerRepository.findByRiskLevel(riskLevel);
    }

    private int calculateCreditScore(Customer customer) {
        int score = 500;
        if (customer.getMonthlyIncome() != null) {
            if (customer.getMonthlyIncome() > 100000) score += 100;
            else if (customer.getMonthlyIncome() > 50000) score += 70;
            else if (customer.getMonthlyIncome() > 20000) score += 40;
            else score += 10;
        }
        if (customer.getMonthlyIncome() != null && customer.getExistingDebt() != null
                && customer.getMonthlyIncome() > 0) {
            double dti = customer.getExistingDebt() / customer.getMonthlyIncome();
            if (dti < 0.2) score += 150;
            else if (dti < 0.4) score += 80;
            else if (dti < 0.6) score += 30;
            else score -= 50;
        }
        return Math.min(850, Math.max(300, score));
    }

    private String determineRiskLevel(int creditScore) {
        if (creditScore >= 700) return "LOW";
        else if (creditScore >= 550) return "MEDIUM";
        else return "HIGH";
    }
}