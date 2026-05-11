package com.kelvin.bankingrisksystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String firstName;

    @NotBlank
    @Column(nullable = false)
    private String lastName;

    @Email
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank
    private String phoneNumber;

    @NotBlank
    private String nationalId;

    @Min(0)
    private Double monthlyIncome;

    @Min(0)
    private Double existingDebt;

    private Integer creditScore;
    private String riskLevel;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }

    // Getters
    public Long getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getNationalId() { return nationalId; }
    public Double getMonthlyIncome() { return monthlyIncome; }
    public Double getExistingDebt() { return existingDebt; }
    public Integer getCreditScore() { return creditScore; }
    public String getRiskLevel() { return riskLevel; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setEmail(String email) { this.email = email; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setNationalId(String nationalId) { this.nationalId = nationalId; }
    public void setMonthlyIncome(Double monthlyIncome) { this.monthlyIncome = monthlyIncome; }
    public void setExistingDebt(Double existingDebt) { this.existingDebt = existingDebt; }
    public void setCreditScore(Integer creditScore) { this.creditScore = creditScore; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
}