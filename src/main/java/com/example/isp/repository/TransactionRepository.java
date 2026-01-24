package com.example.isp.repository;

import com.example.isp.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByCustomerIdOrderByDateDesc(Long customerId);

    List<Transaction> findByCustomerId(Long customerId);
}