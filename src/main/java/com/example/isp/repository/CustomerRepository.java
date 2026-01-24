package com.example.isp.repository;

import com.example.isp.model.Customer;
import com.example.isp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByMobileNumber(String mobileNumber);

    // --- ADD THIS NEW METHOD ---
    Optional<Customer> findByUser(User user);

}