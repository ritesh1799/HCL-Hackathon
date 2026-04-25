package com.fraud.fraud_detections.service;


import com.fraud.fraud_detections.dto.TransactionRequest;
import com.fraud.fraud_detections.rules.FraudRule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RuleEngine {

    private final List<FraudRule> rules;

    public Mono<List<String>> evaluate(TransactionRequest tx) {
        return Flux.fromIterable(rules)
                .flatMap(rule ->
                        rule.evaluate(tx)
                                .filter(Boolean::booleanValue)
                                .map(r -> rule.ruleName())
                )
                .collectList();
    }
}