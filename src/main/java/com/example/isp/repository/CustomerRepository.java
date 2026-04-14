package com.example.isp.repository;

import com.example.isp.model.Customer;
import com.example.isp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByMobileNumber(String mobileNumber);

    Optional<Customer> findByUser(User user);

    List<Customer> findByStatusAndPlanExpiryDateLessThan(String status, String todayDate);
}