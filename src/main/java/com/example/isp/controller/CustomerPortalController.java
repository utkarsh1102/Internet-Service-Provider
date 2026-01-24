package com.example.isp.controller;

import com.example.isp.model.Customer;
import com.example.isp.model.Transaction;
import com.example.isp.model.User;
import com.example.isp.repository.CustomerRepository;
import com.example.isp.repository.TransactionRepository;
import com.example.isp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/customer")
public class CustomerPortalController {

    @Autowired private CustomerRepository customerRepository;
    @Autowired private UserRepository userRepository;
    @Autowired
    private TransactionRepository transactionRepository;


    @GetMapping("/profile")
    public Customer getMyProfile() {
        // 1. Get the logged-in username (mobile number)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        // 2. Find the User -> Then Find the Customer linked to that User
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return customerRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Customer profile not found"));
    }

    // 2. Add this NEW method inside the class
    @GetMapping("/transactions")
    public List<Transaction> getMyTransactions(Principal principal) {
        // A. Find the logged-in customer
        Customer customer = customerRepository.findByMobileNumber(principal.getName())
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // B. Return ONLY transactions belonging to this customer ID
        // (This uses the same logic the Admin uses to view a specific customer's history)
        return transactionRepository.findByCustomerId(customer.getId());
    }
}