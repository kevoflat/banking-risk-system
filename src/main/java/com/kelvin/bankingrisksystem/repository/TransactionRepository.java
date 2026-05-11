package com.kelvin.bankingrisksystem.repository;

import com.kelvin.bankingrisksystem.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByCustomerId(Long customerId);
    List<Transaction> findByFlagStatus(String flagStatus);

    @Query("SELECT t FROM Transaction t WHERE t.fraudScore > ?1")
    List<Transaction> findHighRiskTransactions(Double threshold);

    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.customer.id = ?1 AND t.flagStatus = 'FRAUDULENT'")
    Long countFraudulentByCustomer(Long customerId);
}