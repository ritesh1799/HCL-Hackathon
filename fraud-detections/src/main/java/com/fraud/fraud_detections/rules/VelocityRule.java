package com.fraud.fraud_detections.rules;

import com.fraud.fraud_detections.dto.TransactionRequest;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class VelocityRule implements FraudRule {

    private static final long WINDOW_MS = 5*60*1000;

    private final ConcurrentHashMap<String, Deque<Long>> userTxMap = new ConcurrentHashMap<>();

    @Override
    public Mono<Boolean> evaluate(TransactionRequest tx) {

        userTxMap.putIfAbsent(tx.getUserId(), new ConcurrentLinkedDeque<>());
        Deque<Long> timestamps = userTxMap.get(tx.getUserId());

        long now = Instant.now().toEpochMilli();

        // Remove old transactions outside 5 min window
        while (!timestamps.isEmpty() && (now - timestamps.peekFirst()) > WINDOW_MS) {
            timestamps.pollFirst();
        }

        // Add current transaction
        timestamps.addLast(now);

        int size = timestamps.size();

        int score = getScore(size);

        return Mono.just(score >= 15); // fraud threshold
    }
    private int getScore(int count) {
        if (count <= 3) return 0;
        if (count <= 5) return 15;
        return 30;
    }

    @Override
    public String ruleName() {
        return "VELOCITY_CHECK";
    }
}
