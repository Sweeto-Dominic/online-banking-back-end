package com.example.onlineBanking.service;

import com.example.onlineBanking.dto.CustomerRegistrationRequest;
import com.example.onlineBanking.dto.UpdateCustomerRequest;
import com.example.onlineBanking.modal.Customer;

import java.util.List;

public interface CustomerService {
    Customer registerCustomer(CustomerRegistrationRequest request);
    Customer registerEmployee(CustomerRegistrationRequest request);
    Customer updateCustomer(int customerId, UpdateCustomerRequest request);
    void softDeleteCustomer(int customerId);
    List<Customer> getAllCustomers();
    Customer getCustomerById(int customerId);
    List<Customer> searchCustomers(String searchTerm);
    void changePassword(int customerId, String oldPassword, String newPassword);
    void changePasswordByUserId(int userId, String oldPassword, String newPassword);
    Customer toggleCustomerVerification(int customerId, boolean isVerified);
    Customer toggleCustomerStatus(int customerId, boolean isActive);
}