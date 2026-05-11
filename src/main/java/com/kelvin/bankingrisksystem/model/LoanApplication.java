package com.kelvin.bankingrisksystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "loan_applications")
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @NotNull
    @Min(1000)
    private Double loanAmount;

    @NotNull
    @Min(1)
    @Max(360)
    private Integer termMonths;

    @NotBlank
    private String purpose;

    private Double riskScore;
    private String status;
    private String riskCategory;
    private Double monthlyRepayment;
    private Double interestRate;

    @Column(updatable = false)
    private LocalDateTime appliedAt;
    private LocalDateTime decidedAt;

    @PrePersist
    protected void onCreate() {
        appliedAt = LocalDateTime.now();
        status = "PENDING";
    }

    // Getters
    public Long getId() { return id; }
    public Customer getCustomer() { return customer; }
    public Double getLoanAmount() { return loanAmount; }
    public Integer getTermMonths() { return termMonths; }
    public String getPurpose() { return purpose; }
    public Double getRiskScore() { return riskScore; }
    public String getStatus() { return status; }
    public String getRiskCategory() { return riskCategory; }
    public Double getMonthlyRepayment() { return monthlyRepayment; }
    public Double getInterestRate() { return interestRate; }
    public LocalDateTime getAppliedAt() { return appliedAt; }
    public LocalDateTime getDecidedAt() { return decidedAt; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public void setLoanAmount(Double loanAmount) { this.loanAmount = loanAmount; }
    public void setTermMonths(Integer termMonths) { this.termMonths = termMonths; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public void setRiskScore(Double riskScore) { this.riskScore = riskScore; }
    public void setStatus(String status) { this.status = status; }
    public void setRiskCategory(String riskCategory) { this.riskCategory = riskCategory; }
    public void setMonthlyRepayment(Double monthlyRepayment) { this.monthlyRepayment = monthlyRepayment; }
    public void setInterestRate(Double interestRate) { this.interestRate = interestRate; }
    public void setDecidedAt(LocalDateTime decidedAt) { this.decidedAt = decidedAt; }
}