package com.fraud.fraud_detections.rules;

import com.fraud.fraud_detections.dto.TransactionRequest;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class AmountRule implements FraudRule {

    private final ConcurrentHashMap<String, AtomicLong> totalAmount = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicLong> countMap = new ConcurrentHashMap<>();

    @Override
    public Mono<Boolean> evaluate(TransactionRequest tx) {

        totalAmount.putIfAbsent(tx.getUserId(), new AtomicLong(0));
        countMap.putIfAbsent(tx.getUserId(), new AtomicLong(0));

        long count = countMap.get(tx.getUserId()).get();
        double avg = count == 0 ? tx.getAmount() :
                totalAmount.get(tx.getUserId()).get() / (double) count;

        int score = calculateScore(tx.getAmount(), avg);
        // update stats AFTER calculation
        totalAmount.get(tx.getUserId()).addAndGet(tx.getAmount().longValue());
        countMap.get(tx.getUserId()).incrementAndGet();

        return Mono.just(score >= 20);
    }

    private int calculateScore(double amount, double avg) {

        if (avg == 0) return 0;

        double ratio = amount / avg;

        if (ratio <= 2) return 0;
        if (ratio <= 3) return 10;
        if (ratio <= 5) return 20;
        return 30; // or 40 for extreme fraud
    }

    @Override
    public String ruleName() {
        return "AMOUNT_ANOMALY";
    }
}