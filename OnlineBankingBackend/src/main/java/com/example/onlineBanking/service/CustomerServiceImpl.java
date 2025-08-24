package com.example.onlineBanking.service;

import com.example.onlineBanking.dto.CustomerRegistrationRequest;
import com.example.onlineBanking.dto.UpdateCustomerRequest;
import com.example.onlineBanking.exception.ResourceNotFoundException;
import com.example.onlineBanking.modal.AuditLog;
import com.example.onlineBanking.modal.Customer;
import com.example.onlineBanking.modal.Role;
import com.example.onlineBanking.modal.User;
import com.example.onlineBanking.repository.AuditLogRepository;
import com.example.onlineBanking.repository.CustomerRepository;
import com.example.onlineBanking.repository.RoleRepository;
import com.example.onlineBanking.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private AuditLogRepository auditLogRepository;

    @Override
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Override
    public Customer getCustomerById(int customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));
    }

    @Override
    public List<Customer> searchCustomers(String searchTerm) {
        List<Customer> allCustomers = customerRepository.findAll();
        return allCustomers.stream()
                .filter(customer -> {
                    User user = customer.getUser();
                    return user.getFirstName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                           user.getLastName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                           user.getEmail().toLowerCase().contains(searchTerm.toLowerCase()) ||
                           customer.getCity().toLowerCase().contains(searchTerm.toLowerCase()) ||
                           customer.getState().toLowerCase().contains(searchTerm.toLowerCase());
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Customer registerCustomer(CustomerRegistrationRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalStateException("Username is already in use.");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalStateException("Email is already in use.");
        }
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new IllegalStateException("Phone number is already in use.");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        
        Role customerRole = roleRepository.findByRoleName("CUSTOMER")
            .orElseThrow(() -> new RuntimeException("Error: Customer role not found."));
        user.setRole(customerRole);
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());
        
        User savedUser = userRepository.save(user);

        Customer customer = new Customer();
        customer.setUser(savedUser);
        customer.setSsn(request.getSsn());
        customer.setAddress(request.getAddress());
        customer.setCity(request.getCity());
        customer.setState(request.getState());
        customer.setPostalCode(request.getPostalCode());
        customer.setVerified(false);
        
        Customer savedCustomer = customerRepository.save(customer);
        
        // Set the customer ID in the user entity for easy access
        savedUser.setCustomerId(savedCustomer.getCustomerId());
        userRepository.save(savedUser);

        logActivity(savedUser, "CREATE", "customers", savedCustomer.getCustomerId());
        
        return savedCustomer;
    }

    @Override
    @Transactional
    public Customer registerEmployee(CustomerRegistrationRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalStateException("Username is already in use.");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalStateException("Email is already in use.");
        }
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new IllegalStateException("Phone number is already in use.");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        
        Role employeeRole = roleRepository.findByRoleName("EMPLOYEE")
            .orElseThrow(() -> new RuntimeException("Error: Employee role not found."));
        user.setRole(employeeRole);
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());
        
        User savedUser = userRepository.save(user);

        Customer customer = new Customer();
        customer.setUser(savedUser);
        customer.setSsn(request.getSsn());
        customer.setAddress(request.getAddress());
        customer.setCity(request.getCity());
        customer.setState(request.getState());
        customer.setPostalCode(request.getPostalCode());
        customer.setVerified(false);
        
        Customer savedCustomer = customerRepository.save(customer);
        
        // Set the customer ID in the user entity for easy access
        savedUser.setCustomerId(savedCustomer.getCustomerId());
        userRepository.save(savedUser);

        logActivity(savedUser, "CREATE", "employees", savedCustomer.getCustomerId());
        
        return savedCustomer;
    }
    
//    Update Customer

    @Override
    @Transactional
    public Customer updateCustomer(int customerId, UpdateCustomerRequest request) {
    	System.out.println("inside update cust");
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));

        User user = customer.getUser();

        userRepository.findByEmail(request.getEmail()).ifPresent(existingUser -> {
            if (existingUser.getUserId() != user.getUserId()) {
                throw new IllegalStateException("Email is already in use.");
            }
        });

        userRepository.findByPhone(request.getPhone()).ifPresent(existingUser -> {
            if (existingUser.getUserId() != user.getUserId()) {
                throw new IllegalStateException("Phone number is already in use.");
            }
        });

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        userRepository.save(user);

        customer.setAddress(request.getAddress());
        customer.setCity(request.getCity());
        customer.setState(request.getState());
        customer.setPostalCode(request.getPostalCode());
        Customer updatedCustomer = customerRepository.save(customer);

        logActivity(user, "UPDATE", "customers", customerId);

        return updatedCustomer;
    }
    
//    Delete Customer
    
    @Override
    @Transactional
    public void softDeleteCustomer(int customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));

        User user = customer.getUser();

        if (!user.isActive()) {
            throw new IllegalStateException("Customer with ID " + customerId + " is already inactive.");
        }

        user.setActive(false);
        userRepository.save(user);

        logActivity(user, "DEACTIVATE", "customers", customerId);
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

        @Override
    public void changePassword(int customerId, String oldPassword, String newPassword) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));

        User user = customer.getUser();
        
        // Validate old password
        if (!user.getPassword().equals(oldPassword)) {
            throw new IllegalStateException("Old password is incorrect");
        }
        
        // Validate new password requirements
        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalStateException("New password must be at least 8 characters long");
        }
        
        // In a real application, you would hash the new password
        // For now, we'll just update the password
        user.setPassword(newPassword);
        userRepository.save(user);
        
        logActivity(user, "CHANGE_PASSWORD", "users", user.getUserId());
    }

    @Override
    public void changePasswordByUserId(int userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        // Validate old password
        if (!user.getPassword().equals(oldPassword)) {
            throw new IllegalStateException("Old password is incorrect");
        }
        
        // Validate new password requirements
        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalStateException("New password must be at least 8 characters long");
        }
        
        // In a real application, you would hash the new password
        // For now, we'll just update the password
        user.setPassword(newPassword);
        userRepository.save(user);
        
        logActivity(user, "CHANGE_PASSWORD", "users", user.getUserId());
    }

    @Override
    @Transactional
    public Customer toggleCustomerVerification(int customerId, boolean isVerified) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));

        customer.setVerified(isVerified);
        Customer updatedCustomer = customerRepository.save(customer);

        logActivity(customer.getUser(), "UPDATE_VERIFICATION", "customers", customerId);

        return updatedCustomer;
    }

    @Override
    @Transactional
    public Customer toggleCustomerStatus(int customerId, boolean isActive) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + customerId));

        User user = customer.getUser();
        user.setActive(isActive);
        userRepository.save(user);

        logActivity(user, isActive ? "ACTIVATE" : "DEACTIVATE", "customers", customerId);

        return customer;
    }
}
