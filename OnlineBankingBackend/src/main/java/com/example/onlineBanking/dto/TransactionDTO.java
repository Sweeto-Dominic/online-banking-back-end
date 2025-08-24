package com.example.onlineBanking.dto;

import com.example.onlineBanking.modal.Transaction;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionDTO {

    private int transactionId;
    private String fromAccountNumber;
    private String toAccountNumber;
    private BigDecimal amount;
    private String transactionType;

    private LocalDateTime createdAt;

    // Constructor to map from the Transaction entity
    public TransactionDTO(Transaction transaction) {
        this.transactionId = transaction.getTransactionId();
        this.fromAccountNumber = (transaction.getFromAccount() != null) ? transaction.getFromAccount().getAccountNumber() : null;
        this.toAccountNumber = (transaction.getToAccount() != null) ? transaction.getToAccount().getAccountNumber() : null;
        this.amount = transaction.getAmount();
        this.transactionType = transaction.getTransactionType().toString();

        this.createdAt = transaction.getCreatedAt();
    }

    // Getters and Setters
    public int getTransactionId() { return transactionId; }
    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }
    public String getFromAccountNumber() { return fromAccountNumber; }
    public void setFromAccountNumber(String fromAccountNumber) { this.fromAccountNumber = fromAccountNumber; }
    public String getToAccountNumber() { return toAccountNumber; }
    public void setToAccountNumber(String toAccountNumber) { this.toAccountNumber = toAccountNumber; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getTransactionType() { return transactionType; }
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}