package com.example.onlineBanking.repository;

import com.example.onlineBanking.modal.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccountRepository extends JpaRepository<Account, Integer> {
    List<Account> findByCustomerCustomerId(int customerId);
    
    /**
     * Check if an account number already exists
     */
    boolean existsByAccountNumber(String accountNumber);
    
    /**
     * Find account by account number
     */
    java.util.Optional<Account> findByAccountNumber(String accountNumber);
}
