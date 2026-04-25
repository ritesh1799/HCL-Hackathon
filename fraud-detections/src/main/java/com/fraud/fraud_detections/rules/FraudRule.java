package com.fraud.fraud_detections.rules;

import com.fraud.fraud_detections.dto.TransactionRequest;
import reactor.core.publisher.Mono;

public interface FraudRule {
    Mono<Boolean> evaluate(TransactionRequest tx);
    String ruleName();
}