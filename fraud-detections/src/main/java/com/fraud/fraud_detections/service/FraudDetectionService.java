package com.fraud.fraud_detections.service;

import com.fraud.fraud_detections.dto.FraudResponse;
import com.fraud.fraud_detections.dto.TransactionRequest;
import com.fraud.fraud_detections.metrics.FraudMetrics;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FraudDetectionService {

    private final RuleEngine engine;
    private final FraudMetrics metrics;

    public Mono<FraudResponse> detect(TransactionRequest tx) {
        return engine.evaluate(tx)
                .map(rules -> {

                    boolean fraud = !rules.isEmpty();

                    if (fraud) metrics.incrementFraud();
                    else metrics.incrementSuccess();

                    return FraudResponse.builder()
                            .fraud(fraud)
                            .transactionId(UUID.randomUUID().toString())
                            .rules(rules)
                            .message(fraud ? "Fraud detected" : "Safe transaction")
                            .processedAt(Instant.now())
                            .build();
                });
    }
}
