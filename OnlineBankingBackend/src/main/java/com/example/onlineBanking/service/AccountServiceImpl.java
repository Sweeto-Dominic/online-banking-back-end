package com.example.onlineBanking.service;

import com.example.onlineBanking.dto.CreateAccountRequest;
import com.example.onlineBanking.exception.ResourceNotFoundException;
import com.example.onlineBanking.modal.*;
import com.example.onlineBanking.repository.AccountRepository;
import com.example.onlineBanking.repository.AuditLogRepository;
import com.example.onlineBanking.repository.CustomerRepository;
import com.example.onlineBanking.repository.TransactionRepository;
import com.example.onlineBanking.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AccountServiceImpl implements AccountService {

    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private AuditLogRepository auditLogRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TransactionRepository transactionRepository;

    @Override
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    @Override
    public Account getAccountById(int accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with ID: " + accountId));
    }

    @Override
    public List<Account> getAccountsByCustomerId(int customerId) {
        return accountRepository.findByCustomerCustomerId(customerId);
    }

    @Override
    public List<Account> filterAccounts(String type, String status) {
        List<Account> allAccounts = accountRepository.findAll();
        
        if (type != null && !type.isEmpty()) {
            try {
                Account.AccountType accountType = Account.AccountType.valueOf(type.toUpperCase());
                allAccounts = allAccounts.stream()
                        .filter(account -> account.getAccountType() == accountType)
                        .collect(java.util.stream.Collectors.toList());
            } catch (IllegalArgumentException e) {
                // Invalid account type, return empty list
                return java.util.Collections.emptyList();
            }
        }
        
        if (status != null && !status.isEmpty()) {
            try {
                Account.AccountStatus accountStatus = Account.AccountStatus.valueOf(status.toUpperCase());
                allAccounts = allAccounts.stream()
                        .filter(account -> account.getStatus() == accountStatus)
                        .collect(java.util.stream.Collectors.toList());
            } catch (IllegalArgumentException e) {
                // Invalid account status, return empty list
                return java.util.Collections.emptyList();
            }
        }
        
        return allAccounts;
    }

    @Override
    @Transactional
    public Account createAccount(CreateAccountRequest request) {
        // Find the customer for whom the account is being created
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + request.getCustomerId()));

        Account account = new Account();
        account.setCustomer(customer);
        account.setStatus(Account.AccountStatus.ACTIVE);
        
        // AC 5: Set the creation timestamp
        account.setOpeningDate(LocalDateTime.now());

        // AC 2: Set initial balance based on account type
        String accountTypeStr = request.getAccountType().toUpperCase();
        try {
            Account.AccountType accountType = Account.AccountType.valueOf(accountTypeStr);
            account.setAccountType(accountType);

            // Validate minimum balance requirements
            BigDecimal minBalance = BigDecimal.ZERO;
            if (accountType == Account.AccountType.SAVINGS) {
                minBalance = new BigDecimal("500.00");
            } else if (accountType == Account.AccountType.CURRENT) {
                minBalance = new BigDecimal("5000.00");
            } 

            // Validate initial deposit meets minimum requirement
            BigDecimal initialDeposit = new BigDecimal(request.getBalance());
            if (initialDeposit.compareTo(minBalance) < 0) {
                throw new IllegalArgumentException("Initial deposit must be at least " + minBalance + " for " + accountType + " account.");
            }

            account.setBalance(initialDeposit);
            account.setMinBalance(minBalance);
            
            // Generate unique 12-digit account number
            String accountNumber = generateUniqueAccountNumber();
            account.setAccountNumber(accountNumber);

        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid account type: '" + request.getAccountType() + "'. Must be SAVINGS or CURRENT.");
        }

        // AC 3: Save the account record to the database
        Account savedAccount = accountRepository.save(account);

        // AC 7: Log the activity
        // Note: In a real app, the user would come from the security context (logged-in user)
        User employee = userRepository.findAll().stream()
                .filter(u -> u.getRole().getRoleName().equals("Employee"))
                .findFirst()
                .orElse(customer.getUser()); // Fallback to customer's user if no employee found
        logActivity(employee, "CREATE", "accounts", savedAccount.getAccountId());

        return savedAccount;
    }

    
//    Close Account
    
    @Override
    @Transactional
    public void closeAccount(int accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with ID: " + accountId));

        if (account.getStatus() == Account.AccountStatus.INACTIVE) {
            throw new IllegalStateException("Account is already closed.");
        }



        // AC 1: Prevent closure if pending transactions exist
        if (transactionRepository.hasPendingTransactions(accountId)) {
            throw new IllegalStateException("Account closure failed: There are pending transactions.");
        }

        // AC 2 & 3: Update status and reflect in database
        account.setStatus(Account.AccountStatus.INACTIVE);
        accountRepository.save(account);

        // AC 4 & 6: Record timestamp and log activity
        User actor = findActor(account.getCustomer().getUser());
        logActivity(actor, "CLOSE", "accounts", accountId);
    }

    @Override
    @Transactional
    public void reactivateAccount(int accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with ID: " + accountId));

        if (account.getStatus() == Account.AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is already active.");
        }

        // Update status to ACTIVE
        account.setStatus(Account.AccountStatus.ACTIVE);
        accountRepository.save(account);

        // Log this activity
        User actor = findActor(account.getCustomer().getUser());
        logActivity(actor, "REACTIVATE", "accounts", accountId);
    }

    private User findActor(User fallbackUser) {
        // In a real app, the user would come from the security context
        return userRepository.findAll().stream()
                .filter(u -> u.getRole().getRoleName().equals("Employee"))
                .findFirst()
                .orElse(fallbackUser);
    }
    
    @Override
    @Transactional
    public Account deposit(int accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with ID: " + accountId));

        if (account.getStatus() != Account.AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active.");
        }

        // Add the amount to the current balance
        BigDecimal newBalance = account.getBalance().add(amount);
        account.setBalance(newBalance);
        Account savedAccount = accountRepository.save(account);

        // Log this activity
        User actor = findActor(account.getCustomer().getUser());
        logActivity(actor, "DEPOSIT", "accounts", accountId);
        createTransactionRecord(null, savedAccount, amount, Transaction.TransactionType.DEPOSIT, actor);

        return savedAccount;
    }

    @Override
    @Transactional
    public Account withdraw(int accountId, BigDecimal amount) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with ID: " + accountId));

        if (account.getStatus() != Account.AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active.");
        }

        // Check for minimum balance
        BigDecimal newBalance = account.getBalance().subtract(amount);
        if (newBalance.compareTo(account.getMinBalance()) < 0) {
            throw new IllegalStateException("Withdrawal failed: Insufficient funds.");
        }

        // Subtract the amount from the current balance
        account.setBalance(newBalance);
        Account savedAccount = accountRepository.save(account);
        
        // Log this activity
        User actor = findActor(account.getCustomer().getUser());
        logActivity(actor, "WITHDRAWAL", "accounts", accountId);
        createTransactionRecord(savedAccount, null, amount, Transaction.TransactionType.WITHDRAWAL, actor);

        return savedAccount;
    }
    
    // Helper method to create a transaction record for deposits/withdrawals
    private void createTransactionRecord(Account fromAccount, Account toAccount, BigDecimal amount, Transaction.TransactionType type, User initiatedBy) {
        Transaction transaction = new Transaction();
        transaction.setFromAccount(fromAccount);
        transaction.setToAccount(toAccount);
        transaction.setAmount(amount);
        transaction.setTransactionType(type);
        transaction.setStatus(Transaction.TransactionStatus.COMPLETED);
        transaction.setCreatedAt(LocalDateTime.now());
        transaction.setInitiatedBy(initiatedBy);
        transactionRepository.save(transaction);
    }
    
    private void logActivity(User user, String action, String tableName, int recordId) {
        AuditLog log = new AuditLog();
        log.setModifiedBy(user.getUsername());
        log.setUserId(user.getUserId());
        log.setAction(action);
        log.setTableName(tableName);
        log.setRecordId(recordId);
        log.setModifiedBy(user.getUsername());
        log.setTimestamp(LocalDateTime.now());
        auditLogRepository.save(log);
    }
    
    /**
     * Generates a unique 12-digit account number
     * Format: 2-digit bank code + 2-digit branch code + 8-digit sequential number
     */
    private String generateUniqueAccountNumber() {
        String accountNumber;
        boolean isUnique = false;
        int attempts = 0;
        final int MAX_ATTEMPTS = 20; // Prevent infinite loops
        
        do {
            attempts++;
            if (attempts > MAX_ATTEMPTS) {
                // Fallback: use timestamp as account number
                long timestamp = System.currentTimeMillis();
                return "12" + String.format("%010d", timestamp % 10000000000L);
            }
            
            // Generate account number: 12 digits
            // Format: 2-digit bank code (12) + 2-digit branch code (01) + 8-digit sequential number
            String bankCode = "12"; // Bank identifier
            String branchCode = "01"; // Branch identifier
            
            // Use current timestamp and random number for better uniqueness
            long timestamp = System.currentTimeMillis() % 100000000; // Last 8 digits of timestamp
            int random = (int)(Math.random() * 100000); // 5-digit random number
            String sequentialNumber = String.format("%08d", (timestamp + random) % 100000000);
            
            accountNumber = bankCode + branchCode + sequentialNumber;
            
            // Check if this account number already exists
            isUnique = !accountRepository.existsByAccountNumber(accountNumber);
            
        } while (!isUnique);
        
        return accountNumber;
    }
    
    @Override
    public List<String> getAllAccountNumbers() {
        return accountRepository.findAll().stream()
                .map(Account::getAccountNumber)
                .collect(java.util.stream.Collectors.toList());
    }
}
