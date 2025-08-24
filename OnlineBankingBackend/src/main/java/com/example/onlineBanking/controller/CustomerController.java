package com.example.onlineBanking.controller;

import com.example.onlineBanking.dto.CustomerRegistrationRequest;
import com.example.onlineBanking.dto.UpdateCustomerRequest;
import com.example.onlineBanking.dto.ChangePasswordRequest;
import com.example.onlineBanking.exception.ResourceNotFoundException;
import com.example.onlineBanking.modal.Customer;
import com.example.onlineBanking.service.CustomerService;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PatchMapping;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    /**
     * Get all customers
     */
    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers() {
        List<Customer> customers = customerService.getAllCustomers();
        return ResponseEntity.ok(customers);
    }

    /**
     * Get customer by ID
     */
    @GetMapping("/{customerId}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable int customerId) {
        try {
            Customer customer = customerService.getCustomerById(customerId);
            return ResponseEntity.ok(customer);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Search customers by term
     */
    @GetMapping("/search")
    public ResponseEntity<List<Customer>> searchCustomers(@RequestParam String q) {
        List<Customer> customers = customerService.searchCustomers(q);
        return ResponseEntity.ok(customers);
    }

    /**
     * Endpoint to handle new customer registration.
     * @param request The customer registration data transfer object.
     * @return A response entity containing the created customer or an error message.
     */
    
//  Register Customer Details  
    
    @PostMapping("/register")
    public ResponseEntity<?> createCustomer(@Valid @RequestBody CustomerRegistrationRequest request) {
        try {
            // Call the service to execute the registration logic
            Customer newCustomer = customerService.registerCustomer(request);
            
            // On success, return the new customer object with a 201 CREATED status
            return new ResponseEntity<>(newCustomer, HttpStatus.CREATED);
            
        } catch (IllegalStateException e) {
            // If a known error occurs (like a duplicate email), return a 400 BAD REQUEST status
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
            
        } catch (Exception e) {
            // For any other unexpected errors, return a 500 INTERNAL SERVER ERROR status
            return new ResponseEntity<>("An unexpected error occurred.", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

//  Update Customer Details  
    
		@PutMapping("/{customerId}")
		public ResponseEntity<?> updateCustomer(@PathVariable int customerId, @Valid @RequestBody UpdateCustomerRequest request) {
		    try {
		        Customer updatedCustomer = customerService.updateCustomer(customerId, request);
		        return ResponseEntity.ok(updatedCustomer);
		    } catch (ResourceNotFoundException e) {
		        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
		    } catch (IllegalStateException e) {
		        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage()));
		    }
		}
		
//		Delete Customer
		
		@DeleteMapping("/{customerId}")
	    public ResponseEntity<?> deleteCustomer(@PathVariable int customerId) {
	        try {
	            customerService.softDeleteCustomer(customerId);
	            // Acceptance Criteria 3: Provide success response
	            String successMessage = "Customer with ID " + customerId + " has been deactivated successfully.";
	            return ResponseEntity.ok(Map.of("message", successMessage));
	        } catch (ResourceNotFoundException e) {
	            // Acceptance Criteria 3: Provide error response
	            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
	        } catch (IllegalStateException e) {
	            // Acceptance Criteria 3: Provide error response
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage()));
	        }
	    }

    /**
     * Change customer password
     */
    @PostMapping("/{customerId}/change-password")
    public ResponseEntity<?> changePassword(@PathVariable int customerId, @Valid @RequestBody ChangePasswordRequest request) {
        try {
            customerService.changePassword(customerId, request.getOldPassword(), request.getNewPassword());
            return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * Change customer password by user ID
     */
    @PostMapping("/by-user/{userId}/change-password")
    public ResponseEntity<?> changePasswordByUserId(@PathVariable int userId, @Valid @RequestBody ChangePasswordRequest request) {
        try {
            customerService.changePasswordByUserId(userId, request.getOldPassword(), request.getNewPassword());
            return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", e.getMessage()));
        }
    }

    /**
     * Toggle customer verification status (for employees)
     */
    @PatchMapping("/{customerId}/verification")
    public ResponseEntity<?> toggleCustomerVerification(@PathVariable int customerId, @RequestBody Map<String, Boolean> request) {
        try {
            Boolean isVerified = request.get("isVerified");
            if (isVerified == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "isVerified field is required"));
            }
            
            Customer updatedCustomer = customerService.toggleCustomerVerification(customerId, isVerified);
            return ResponseEntity.ok(updatedCustomer);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Failed to update verification status"));
        }
    }

    /**
     * Toggle customer active status (for employees)
     */
    @PatchMapping("/{customerId}/status")
    public ResponseEntity<?> toggleCustomerStatus(@PathVariable int customerId, @RequestBody Map<String, Boolean> request) {
        try {
            Boolean isActive = request.get("isActive");
            if (isActive == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "isActive field is required"));
            }
            
            Customer updatedCustomer = customerService.toggleCustomerStatus(customerId, isActive);
            return ResponseEntity.ok(updatedCustomer);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Failed to update customer status"));
        }
    }
}
