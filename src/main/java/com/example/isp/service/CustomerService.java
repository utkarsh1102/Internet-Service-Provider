package com.example.isp.service;

import com.example.isp.dto.CustomerRegistrationDTO;
import com.example.isp.model.*;
import com.example.isp.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Random;

@Service
public class CustomerService {

    @Autowired private UserRepository userRepository;
    @Autowired private CustomerRepository customerRepository;
    @Autowired private PlanRepository planRepository;
    @Autowired private TransactionRepository transactionRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Transactional
    public String registerCustomer(CustomerRegistrationDTO request) {
        // 1. Check if user exists
        if (userRepository.existsByUsername(request.getMobileNumber())) {
            throw new RuntimeException("Mobile Number already registered!");
        }

        // 2. Create User (Login)
        String rawPassword = generateRandomPassword();
        User newUser = new User();
        newUser.setUsername(request.getMobileNumber());
        newUser.setPassword(passwordEncoder.encode(rawPassword));
        newUser.setRole("ROLE_CUSTOMER");
        User savedUser = userRepository.save(newUser);

        // 3. Get Plan
        Plan selectedPlan = planRepository.findById(request.getPlanId())
                .orElseThrow(() -> new RuntimeException("Plan not found"));

        // 4. Create Customer (Profile)
        Customer newCustomer = new Customer();
        newCustomer.setUser(savedUser);
        newCustomer.setFullName(request.getFullName());
        newCustomer.setFatherName(request.getFatherName());
        newCustomer.setMobileNumber(request.getMobileNumber());
        newCustomer.setAadharNumber(request.getAadharNumber());
        newCustomer.setAddress(request.getAddress());

        // Activate Plan
        newCustomer.setCurrentPlan(String.valueOf(selectedPlan));
//        newCustomer.setPlanStartDate(LocalDate.now());
//        newCustomer.setPlanExpiryDate(LocalDate.now().plusDays(selectedPlan.getDurationDays()));
        newCustomer.setStatus("Active");

        Customer savedCustomer = customerRepository.save(newCustomer);

        // 5. Create First Transaction (Installation/First Bill)
        Transaction initialTxn = new Transaction();
        initialTxn.setCustomer(savedCustomer);
        initialTxn.setDate(LocalDate.now());
        initialTxn.setTransactionId("TXN" + System.currentTimeMillis());
        initialTxn.setDescription("New Connection - " + selectedPlan.getPlanName());
        initialTxn.setAmount(request.getPaidAmount());
        initialTxn.setType(request.getPaymentMode());
        initialTxn.setStatus("Success");


        transactionRepository.save(initialTxn);

        // Return credentials to Admin
        return "SUCCESS! User: " + request.getMobileNumber() + " | Pass: " + rawPassword;
    }

    private String generateRandomPassword() {
        // Simple 6 char random password
        return String.valueOf(new Random().nextInt(900000) + 100000);
    }
}