package com.kelvin.bankingrisksystem.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @NotNull
    @Min(1)
    private Double amount;

    @NotBlank
    private String type;

    @NotBlank
    private String description;

    private Double fraudScore;
    private String flagStatus;
    private String recipientAccount;

    @Column(updatable = false)
    private LocalDateTime transactedAt;

    @PrePersist
    protected void onCreate() {
        transactedAt = LocalDateTime.now();
        flagStatus = "NORMAL";
    }

    // Getters
    public Long getId() { return id; }
    public Customer getCustomer() { return customer; }
    public Double getAmount() { return amount; }
    public String getType() { return type; }
    public String getDescription() { return description; }
    public Double getFraudScore() { return fraudScore; }
    public String getFlagStatus() { return flagStatus; }
    public String getRecipientAccount() { return recipientAccount; }
    public LocalDateTime getTransactedAt() { return transactedAt; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public void setAmount(Double amount) { this.amount = amount; }
    public void setType(String type) { this.type = type; }
    public void setDescription(String description) { this.description = description; }
    public void setFraudScore(Double fraudScore) { this.fraudScore = fraudScore; }
    public void setFlagStatus(String flagStatus) { this.flagStatus = flagStatus; }
    public void setRecipientAccount(String recipientAccount) { this.recipientAccount = recipientAccount; }
}