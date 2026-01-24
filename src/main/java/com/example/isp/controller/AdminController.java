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
    public Map<String, String> addCustomer(@RequestBody Map<String, String> data) {
        String name = data.get("name");
        String mobile = data.get("mobile");
        String father = data.get("father");
        String aadhar = data.get("aadhar");
        String address = data.get("address");
        String plan = data.get("plan");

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
        newCustomer.setCurrentPlan(plan);
        newCustomer.setStatus("Active");
        newCustomer.setUser(savedUser);

        // --- THIS IS THE NEW LINE ---
        newCustomer.setPlainPassword(rawPassword);

        customerRepository.save(newCustomer);

        return Map.of("message", "Success", "generatedPassword", rawPassword, "username", mobile);
    }

    // --- 2. UPDATE CUSTOMER (Fixed to include Password) ---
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

            // 2. Dates
            customer.setPlanPurchaseDate(data.get("planPurchaseDate"));
            customer.setPlanExpiryDate(data.get("planExpiryDate"));

            // 3. NEW: Wallet Balance Logic
            String balanceStr = data.get("walletBalance");
            if (balanceStr != null && !balanceStr.isEmpty()) {
                try {
                    customer.setWalletBalance(Double.parseDouble(balanceStr));
                } catch (NumberFormatException e) {
                    // If invalid number, ignore or set to 0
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

//    // --- 3. DELETE CUSTOMER ---
//    @DeleteMapping("/delete-customer/{id}")
//    public Map<String, String> deleteCustomer(@PathVariable Long id) {
//        Customer customer = customerRepository.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
//        User linkedUser = customer.getUser();
//        customerRepository.delete(customer);
//        if (linkedUser != null) userRepository.delete(linkedUser);
//        return Map.of("message", "Deleted");
//    }

    // --- 3. DELETE CUSTOMER (Safe Delete) ---
    @DeleteMapping("/delete-customer/{id}")
    public Map<String, String> deleteCustomer(@PathVariable Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer Not found"));

        // 1. Find all transactions for this customer
        List<com.example.isp.model.Transaction> transactions = transactionRepository.findByCustomerIdOrderByDateDesc(id);

        // 2. Unlink transactions (Save the Name, Remove the ID)
        for (com.example.isp.model.Transaction txn : transactions) {
            // Save the name permanently if it's not already there
            if (txn.getCustomerName() == null || txn.getCustomerName().isEmpty()) {
                txn.setCustomerName(customer.getFullName());
            }
            // Remove the link to the customer table
            txn.setCustomer(null);

            transactionRepository.save(txn);
        }

        // 3. Now it is safe to delete the customer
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
            inquiry.setStatus(data.get("status")); // Set "Closed" or "Open"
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
        // This will return an empty list [] for now, which is exactly what you want
        return transactionRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    // --- 7. GET TRANSACTIONS FOR A SPECIFIC CUSTOMER ---
    @GetMapping("/transactions/{customerId}")
    public List<com.example.isp.model.Transaction> getCustomerTransactions(@PathVariable Long customerId) {
        return transactionRepository.findByCustomerIdOrderByDateDesc(customerId);
    }


// --- 8. ADD MANUAL TRANSACTION (Corrected) ---
    @PostMapping("/add-transaction")
    public com.example.isp.model.Transaction addTransaction(@RequestBody Map<String, Object> data) {
        // 1. Find Customer
        Long customerId = Long.valueOf(data.get("customerId").toString());
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // 2. Create Transaction Object
        com.example.isp.model.Transaction txn = new com.example.isp.model.Transaction();
        txn.setTransactionId("TXN" + System.currentTimeMillis());
        txn.setCustomer(customer);
        txn.setCustomerName(customer.getFullName());
        txn.setDescription((String) data.get("description"));

        // 3. Handle Amount
        txn.setAmount(Double.valueOf(data.get("amount").toString()));

        // 4. Handle Type & Status
        txn.setType((String) data.get("type"));
        txn.setStatus((String) data.get("status"));

        // 5. Handle Activation Date (Parse "YYYY-MM-DD")
        String dateStr = (String) data.get("date");
        if (dateStr != null && !dateStr.isEmpty()) {
            txn.setDate(java.time.LocalDate.parse(dateStr));
        } else {
            txn.setDate(java.time.LocalDate.now());
        }

        // 6. Handle Payment Date (NEW FIELD)
        String payDateStr = (String) data.get("paymentDate");
        if (payDateStr != null && !payDateStr.isEmpty()) {
            txn.setPaymentDate(java.time.LocalDate.parse(payDateStr));
        } else {
            // Optional: Default to today if empty, or leave null
            txn.setPaymentDate(java.time.LocalDate.now());
        }

        return transactionRepository.save(txn);
    }

    // --- UPDATE TRANSACTION (Corrected) ---
    @PutMapping("/update-transaction/{txnId}")
    public Transaction updateTransaction(@PathVariable Long txnId, @RequestBody Map<String, String> payload) {
        return transactionRepository.findById(txnId).map(txn -> {

            // Existing Fields
            txn.setDate(java.time.LocalDate.parse(payload.get("date")));
            txn.setType(payload.get("type"));
            txn.setDescription(payload.get("description"));
            txn.setAmount(Double.parseDouble(payload.get("amount")));
            txn.setStatus(payload.get("status"));

            // --- NEW: Update Payment Date ---
            String payDateStr = payload.get("paymentDate");
            if(payDateStr != null && !payDateStr.isEmpty()) {
                txn.setPaymentDate(java.time.LocalDate.parse(payDateStr));
            }

            return transactionRepository.save(txn);
        }).orElseThrow(() -> new RuntimeException("Transaction not found"));
    }


}