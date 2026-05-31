package com.example.isp.controller;

import com.example.isp.model.Customer;
import com.example.isp.model.Inquiry;
import com.example.isp.model.Transaction;
import com.example.isp.model.User;
import com.example.isp.repository.CustomerRepository;
import com.example.isp.repository.InquiryRepository;
import com.example.isp.repository.TransactionRepository;
import com.example.isp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired private CustomerRepository customerRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private InquiryRepository inquiryRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private TransactionRepository transactionRepository;

    @PostMapping("/add-customer")
    public Map<String, String> addCustomer(@RequestBody com.example.isp.dto.CustomerRegistrationDTO data) {
        String name = data.getFullName();
        String mobile = data.getMobileNumber();
        String father = data.getFatherName();
        String aadhar = data.getAadharNumber();
        String address = data.getAddress();

        // Grab the new fields from the incoming payload DTO
        java.time.LocalDate registrationDate = data.getRegistrationDate();
        Integer customUserId = data.getUserId();

        if (userRepository.findByUsername(mobile).isPresent()) {
            throw new RuntimeException("Customer already exists!");
        }

        String rawPassword = generateRandomPassword();

        // 1. Save Encrypted Password for Login (User Table)
        User newUser = new User();
        newUser.setUsername(mobile);
        newUser.setPassword(passwordEncoder.encode(rawPassword));
        newUser.setRole("CUSTOMER");
        newUser.setEnabled(true);
        User savedUser = userRepository.save(newUser);

        // 2. Save Details + Plain Password for Admin View (Customer Table)
        Customer newCustomer = new Customer();
        newCustomer.setFullName(name);
        newCustomer.setFatherName(father);
        newCustomer.setMobileNumber(mobile);
        newCustomer.setAadharNumber(aadhar);
        newCustomer.setAddress(address);

        // Fallback safety logic if no specific plan string was sent from the front-end form
        newCustomer.setCurrentPlan("New Installation");
        newCustomer.setStatus("Active");
        newCustomer.setUser(savedUser);
        newCustomer.setPlainPassword(rawPassword);

        // --- MAP THE NEW FIELDS TO THE ENTITY DATABASE COLUMNS ---
        newCustomer.setRegistrationDate(registrationDate);
        newCustomer.setPortalUserId(customUserId);

        customerRepository.save(newCustomer);

        return Map.of("message", "Success", "generatedPassword", rawPassword, "username", mobile);
    }

    // --- 2. UPDATE CUSTOMER (Fixed to include Password, Registration Date, and User ID) ---
    @PutMapping("/update-customer/{id}")
    public Customer updateCustomer(@PathVariable Long id, @RequestBody Map<String, String> data) {
        return customerRepository.findById(id).map(customer -> {
            // 1. Basic Details
            customer.setFullName(data.get("name"));
            customer.setFatherName(data.get("fatherName"));
            customer.setMobileNumber(data.get("mobile"));
            customer.setCurrentPlan(data.get("plan"));
            customer.setStatus(data.get("status"));
            customer.setAddress(data.get("address"));
            customer.setEmail(data.get("email"));

            // 2. Dates
            customer.setPlanPurchaseDate(data.get("planPurchaseDate"));
            customer.setPlanExpiryDate(data.get("planExpiryDate"));

            // --- SYNCED NEW FEATURE MAPS HERE ---
            String regDateStr = data.get("registrationDate");
            if (regDateStr != null && !regDateStr.isEmpty()) {
                customer.setRegistrationDate(java.time.LocalDate.parse(regDateStr));
            }

            // Convert raw input object values safely to prevent null string mismatches
            String userIdStr = String.valueOf(data.get("userId"));
            if (userIdStr != null && !userIdStr.isEmpty() && !userIdStr.equals("null")) {
                try {
                    customer.setPortalUserId(Integer.parseInt(userIdStr));
                } catch (NumberFormatException e) {
                    System.err.println("Invalid custom user ID format on update: " + userIdStr);
                }
            }

            // 3. Wallet Balance Logic
            String balanceStr = data.get("walletBalance");
            if (balanceStr != null && !balanceStr.isEmpty()) {
                try {
                    customer.setWalletBalance(Double.parseDouble(balanceStr));
                } catch (NumberFormatException e) {
                    System.err.println("Invalid wallet balance format: " + balanceStr);
                }
            }

            // 4. Password Logic
            String newPassword = data.get("password");
            if (newPassword != null && !newPassword.trim().isEmpty()) {
                customer.setPlainPassword(newPassword);
                User linkedUser = customer.getUser();
                if (linkedUser != null) {
                    linkedUser.setPassword(passwordEncoder.encode(newPassword));
                    userRepository.save(linkedUser);
                }
            }

            return customerRepository.save(customer);
        }).orElseThrow(() -> new RuntimeException("Customer not found"));
    }

    // --- 3. DELETE CUSTOMER (Safe Delete) ---
    @DeleteMapping("/delete-customer/{id}")
    public Map<String, String> deleteCustomer(@PathVariable Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer Not found"));

        List<com.example.isp.model.Transaction> transactions = transactionRepository.findByCustomerIdOrderByDateDesc(id);

        for (com.example.isp.model.Transaction txn : transactions) {
            if (txn.getCustomerName() == null || txn.getCustomerName().isEmpty()) {
                txn.setCustomerName(customer.getFullName());
            }
            txn.setCustomer(null);
            transactionRepository.save(txn);
        }

        customerRepository.delete(customer);
        return Map.of("message", "Deleted Successfully");
    }

    // --- GETTERS ---
    @GetMapping("/customers")
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll(Sort.by(Sort.Direction.ASC, "fullName"));
    }

    @GetMapping("/inquiries")
    public List<Inquiry> getAllInquiries() {
        return inquiryRepository.findAll();
    }

    private String generateRandomPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for(int i=0; i<9; i++) sb.append(chars.charAt(random.nextInt(chars.length())));
        return sb.toString();
    }

    // --- 4. UPDATE INQUIRY STATUS (Close/Open) ---
    @PutMapping("/update-inquiry/{id}")
    public Inquiry updateInquiryStatus(@PathVariable Long id, @RequestBody Map<String, String> data) {
        return inquiryRepository.findById(id).map(inquiry -> {
            inquiry.setStatus(data.get("status"));
            return inquiryRepository.save(inquiry);
        }).orElseThrow(() -> new RuntimeException("Inquiry not found"));
    }

    // --- 5. DELETE INQUIRY ---
    @DeleteMapping("/delete-inquiry/{id}")
    public Map<String, String> deleteInquiry(@PathVariable Long id) {
        inquiryRepository.deleteById(id);
        return Map.of("message", "Inquiry Deleted");
    }

    // --- 6. Get Transaction
    @GetMapping("/transactions")
    public List<com.example.isp.model.Transaction> getAllTransactions() {
        return transactionRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    // --- 7. GET TRANSACTIONS FOR A SPECIFIC CUSTOMER ---
    @GetMapping("/transactions/{customerId}")
    public List<com.example.isp.model.Transaction> getCustomerTransactions(@PathVariable Long customerId) {
        return transactionRepository.findByCustomerIdOrderByDateDesc(customerId);
    }

    // --- 8. ADD MANUAL TRANSACTION ---
    @PostMapping("/add-transaction")
    public com.example.isp.model.Transaction addTransaction(@RequestBody Map<String, Object> data) {
        Long customerId = Long.valueOf(data.get("customerId").toString());
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        com.example.isp.model.Transaction txn = new com.example.isp.model.Transaction();
        txn.setTransactionId("TXN" + System.currentTimeMillis());
        txn.setCustomer(customer);
        txn.setCustomerName(customer.getFullName());
        txn.setDescription((String) data.get("description"));
        txn.setAmount(Double.valueOf(data.get("amount").toString()));
        txn.setType((String) data.get("type"));
        txn.setStatus((String) data.get("status"));

        String dateStr = (String) data.get("date");
        if (dateStr != null && !dateStr.isEmpty()) {
            txn.setDate(java.time.LocalDate.parse(dateStr));
        } else {
            txn.setDate(java.time.LocalDate.now());
        }

        String payDateStr = (String) data.get("paymentDate");
        if (payDateStr != null && !payDateStr.isEmpty()) {
            txn.setPaymentDate(java.time.LocalDate.parse(payDateStr));
        } else {
            txn.setPaymentDate(java.time.LocalDate.now());
        }

        return transactionRepository.save(txn);
    }

    // --- UPDATE TRANSACTION ---
    @PutMapping("/update-transaction/{txnId}")
    public Transaction updateTransaction(@PathVariable Long txnId, @RequestBody Map<String, String> payload) {
        return transactionRepository.findById(txnId).map(txn -> {
            txn.setDate(java.time.LocalDate.parse(payload.get("date")));
            txn.setType(payload.get("type"));
            txn.setDescription(payload.get("description"));
            txn.setAmount(Double.parseDouble(payload.get("amount")));
            txn.setStatus(payload.get("status"));

            String payDateStr = payload.get("paymentDate");
            if(payDateStr != null && !payDateStr.isEmpty()) {
                txn.setPaymentDate(java.time.LocalDate.parse(payDateStr));
            }

            return transactionRepository.save(txn);
        }).orElseThrow(() -> new RuntimeException("Transaction not found"));
    }
}