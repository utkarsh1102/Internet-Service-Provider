package com.example.isp.service;

import com.example.isp.model.Customer;
import com.example.isp.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class SubscriptionScheduler {

    @Autowired
    private CustomerRepository customerRepository;

    // The cron expression "0 0 0 * * ?" means: "Run at exactly 12:00 AM (Midnight) every single day"
    @Scheduled(cron = "0 0 0 * * ?")
    public void autoExpireOldPlans() {
        // 1. Get today's date exactly in "YYYY-MM-DD" format (e.g., "2026-04-14")
        String today = LocalDate.now().toString();

        System.out.println("Running Automated Subscription Check for date: " + today);

        // 2. Fetch all customers who are "Active" but have an expiry date older than today
        List<Customer> expiredCustomers = customerRepository.findByStatusAndPlanExpiryDateLessThan("Active", today);

        // 3. If we found any, loop through them and change their status
        if (!expiredCustomers.isEmpty()) {
            for (Customer customer : expiredCustomers) {
                customer.setStatus("Expired");
                // Optional: You can also reset their plan name here if you want
                customer.setCurrentPlan("No Plan");
            }

            // 4. Save all updated customers back to the Hostinger database in one batch
            customerRepository.saveAll(expiredCustomers);
            System.out.println("SUCCESS: Automatically expired " + expiredCustomers.size() + " accounts.");
        } else {
            System.out.println("No accounts to expire today.");
        }
    }
}