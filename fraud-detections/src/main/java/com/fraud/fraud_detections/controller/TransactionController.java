package com.fraud.fraud_detections.controller;

import com.fraud.fraud_detections.dto.FraudResponse;
import com.fraud.fraud_detections.dto.TransactionRequest;
import com.fraud.fraud_detections.kafka.TransactionProducer;
import com.fraud.fraud_detections.service.FraudDetectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionProducer producer;

    @PostMapping
    public Mono<String> publish(@RequestBody TransactionRequest request) {
        return producer.send(request)
                .thenReturn("Transaction sent to Kafka");
    }
}
