package com.fraud.fraud_detections.repository;

import com.fraud.fraud_detections.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Transaction findByUserId(String userId);
}