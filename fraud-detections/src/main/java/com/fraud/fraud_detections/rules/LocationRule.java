package com.fraud.fraud_detections.rules;

import com.fraud.fraud_detections.dto.TransactionRequest;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class LocationRule implements FraudRule {

    private final ConcurrentHashMap<String, TransactionRequest> lastTxMap = new ConcurrentHashMap<>();

    @Override
    public Mono<Boolean> evaluate(TransactionRequest tx) {

        TransactionRequest last = lastTxMap.get(tx.getUserId());

        if (last == null) {
            lastTxMap.put(tx.getUserId(), tx);
            return Mono.just(false);
        }

        long timeDiffMs = tx.getTimestamp() - last.getTimestamp();
        long minutes = timeDiffMs / (1000 * 60);

        int score = calculateScore(last, tx, minutes);

        lastTxMap.put(tx.getUserId(), tx);

        return Mono.just(score >= 20);
    }
    private int calculateScore(TransactionRequest last, TransactionRequest current, long minutes) {

        boolean sameCity = last.getCity().equalsIgnoreCase(current.getCity());
        boolean sameCountry = last.getCountry().equalsIgnoreCase(current.getCountry());

        // SAME CITY, reasonable time
        if (sameCity && minutes >= 1) {
            return 0;
        }

        // DIFFERENT CITY, SAME COUNTRY (plausible)
        if (sameCountry && minutes >= 30) {
            return 10;
        }

        // DIFFERENT COUNTRY, but time is reasonable (flight scenario)
        if (!sameCountry && minutes >= 120) {
            return 25;
        }

        // IMPOSSIBLE TRAVEL (very short time but location changed a lot)
        if (!sameCity && minutes < 30) {
            return 40;
        }

        return 0;
    }
        @Override
        public String ruleName() {
            return "GEO_ANOMALY";
        }
    }
