package com.example.onlineBanking.controller;

import com.example.onlineBanking.dto.CreateAccountRequest;
import com.example.onlineBanking.dto.TransactionAmountRequest;
import com.example.onlineBanking.dto.UpdateAccountStatusRequest;
import com.example.onlineBanking.exception.ResourceNotFoundException;
import com.example.onlineBanking.modal.Account;
import com.example.onlineBanking.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;

    /**
     * Get all accounts
     */
    @GetMapping
    public ResponseEntity<List<Account>> getAllAccounts() {
        List<Account> accounts = accountService.getAllAccounts();
        return ResponseEntity.ok(accounts);
    }

    /**
     * Get account by ID
     */
    @GetMapping("/{accountId}")
    public ResponseEntity<Account> getAccountById(@PathVariable int accountId) {
        try {
            Account account = accountService.getAccountById(accountId);
            return ResponseEntity.ok(account);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Get accounts by customer ID
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Account>> getAccountsByCustomerId(@PathVariable int customerId) {
        List<Account> accounts = accountService.getAccountsByCustomerId(customerId);
        return ResponseEntity.ok(accounts);
    }

    /**
     * Filter accounts by type and status
     */
    @GetMapping("/filter")
    public ResponseEntity<List<Account>> filterAccounts(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status) {
        List<Account> accounts = accountService.filterAccounts(type, status);
        return ResponseEntity.ok(accounts);
    }
    
    @GetMapping("/debug/account-numbers")
    public ResponseEntity<List<String>> getAllAccountNumbers() {
        List<String> accountNumbers = accountService.getAllAccountNumbers();
        return ResponseEntity.ok(accountNumbers);
    }

    @PostMapping
    public ResponseEntity<?> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        try {
            Account newAccount = accountService.createAccount(request);
            // AC 4 & 6: Provide success response in string format
            String successMessage = "Account created successfully with Account ID: " + newAccount.getAccountId();
            return new ResponseEntity<>(successMessage, HttpStatus.CREATED);
        } catch (ResourceNotFoundException e) {
            // AC 6: Provide error response
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        } catch (IllegalArgumentException e) {
            // AC 6: Provide error response
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage()));
        }
    }
    
    
//    Closing Account
    

    @PatchMapping("/{accountId}/status")
    public ResponseEntity<?> updateAccountStatus(@PathVariable int accountId, @RequestBody UpdateAccountStatusRequest request) {
        try {
            // Check if status is null or empty
            if (request.getStatus() == null || request.getStatus().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Status is required"));
            }
            
            String status = request.getStatus().toUpperCase();
            
            // Manual validation
            if (!"ACTIVE".equals(status) && !"INACTIVE".equals(status)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid status. Use 'ACTIVE' or 'INACTIVE'."));
            }
            
            if ("INACTIVE".equals(status)) {
                // Deactivate account
                accountService.closeAccount(accountId);
                String successMessage = "Account with ID " + accountId + " has been successfully deactivated.";
                return ResponseEntity.ok(Map.of("message", successMessage));
            } else if ("ACTIVE".equals(status)) {
                // Reactivate account
                accountService.reactivateAccount(accountId);
                String successMessage = "Account with ID " + accountId + " has been successfully reactivated.";
                return ResponseEntity.ok(Map.of("message", successMessage));
            }
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage()));
        }
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid status. Use 'ACTIVE' or 'INACTIVE'."));
    }
    
//    Depositing money to the account
    
    @PostMapping("/{accountId}/deposit")
    public ResponseEntity<?> deposit(@PathVariable int accountId, @Valid @RequestBody TransactionAmountRequest request) {
        try {
            Account updatedAccount = accountService.deposit(accountId, request.getAmount());
            return ResponseEntity.ok(Map.of(
                    "message", "Deposit successful.",
                    "newBalance", updatedAccount.getBalance()
            ));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/{accountId}/withdraw")
    public ResponseEntity<?> withdraw(@PathVariable int accountId, @Valid @RequestBody TransactionAmountRequest request) {
        try {
            Account updatedAccount = accountService.withdraw(accountId, request.getAmount());
            return ResponseEntity.ok(Map.of(
                    "message", "Withdrawal successful.",
                    "newBalance", updatedAccount.getBalance()
            ));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage()));
        }
    }
}

