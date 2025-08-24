package com.example.onlineBanking.controller;

import com.example.onlineBanking.dto.TransactionDTO;
import com.example.onlineBanking.dto.TransferRequest;
import com.example.onlineBanking.exception.ResourceNotFoundException;
import com.example.onlineBanking.modal.Transaction;
import com.example.onlineBanking.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    /**
     * Get all transactions
     */
    @GetMapping
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        List<Transaction> transactions = transactionService.getAllTransactions();
        return ResponseEntity.ok(transactions);
    }

    /**
     * Get transactions by account ID
     */
    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<Transaction>> getTransactionsByAccountId(@PathVariable int accountId) {
        List<Transaction> transactions = transactionService.getTransactionsByAccountId(accountId);
        return ResponseEntity.ok(transactions);
    }

//	Transfer The money
    @PostMapping("/transfer")
    public ResponseEntity<?> createTransfer(@RequestBody TransferRequest request) {
        try {
            System.out.println("=== TRANSFER REQUEST DEBUG ===");
            System.out.println("Raw request object: " + request);
            System.out.println("fromAccountNumber: " + request.getFromAccountNumber());
            System.out.println("toAccountNumber: " + request.getToAccountNumber());
            System.out.println("amount: " + request.getAmount());
            System.out.println("===============================");
            
            // Manual validation
            if (request.getFromAccountNumber() == null || request.getFromAccountNumber().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Source account number is required"));
            }
            if (request.getToAccountNumber() == null || request.getToAccountNumber().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Destination account number is required"));
            }
            if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Amount must be positive"));
            }
            
            Transaction newTransaction = transactionService.performTransfer(request);
            // AC 5: Provide success response
            return ResponseEntity.ok(Map.of(
                    "message", "Transfer successful.",
                    "transactionId", newTransaction.getTransactionId()
            ));
        } catch (ResourceNotFoundException e) {
            System.out.println("ResourceNotFoundException: " + e.getMessage());
            // AC 5: Provide error response
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        } catch (IllegalStateException | IllegalArgumentException e) {
            System.out.println("IllegalStateException/IllegalArgumentException: " + e.getMessage());
            e.printStackTrace();
            // AC 5: Provide error response
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            System.out.println("Unexpected Exception: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Transfer failed: " + e.getMessage()));
        }
    }

    @PostMapping("/deposit")
    public ResponseEntity<?> createDeposit(@RequestBody Map<String, Object> request) {
        try {
            Integer accountId = (Integer) request.get("accountId");
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String description = (String) request.get("description");
            
            if (accountId == null || amount == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "Account ID and amount are required"));
            }
            
            Transaction transaction = transactionService.createDeposit(accountId, amount, description);
            return ResponseEntity.ok(transaction);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/withdrawal")
    public ResponseEntity<?> createWithdrawal(@RequestBody Map<String, Object> request) {
        try {
            Integer accountId = (Integer) request.get("accountId");
            BigDecimal amount = new BigDecimal(request.get("amount").toString());
            String description = (String) request.get("description");
            
            if (accountId == null || amount == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "Account ID and amount are required"));
            }
            
            Transaction transaction = transactionService.createWithdrawal(accountId, amount, description);
            return ResponseEntity.ok(transaction);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage()));
        }
    }
    
//    Transaction Log
    @GetMapping("/customers/{customerId}/transactions")
    public ResponseEntity<?> getTransactionHistory(
            @PathVariable int customerId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount) {
        try {
            List<TransactionDTO> history = transactionService.getTransactionHistory(customerId, startDate, endDate, minAmount, maxAmount);
            // AC 3: Provide success response
            return ResponseEntity.ok(history);
        } catch (ResourceNotFoundException e) {
            // AC 3: Provide error response
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        }
    }
}