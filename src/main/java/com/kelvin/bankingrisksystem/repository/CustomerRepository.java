package com.kelvin.bankingrisksystem.repository;

import com.kelvin.bankingrisksystem.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByEmail(String email);
    Optional<Customer> findByNationalId(String nationalId);
    List<Customer> findByRiskLevel(String riskLevel);
    boolean existsByEmail(String email);
    boolean existsByNationalId(String nationalId);
}