package com.fraud.fraud_detections.kafka;

import com.fraud.fraud_detections.dto.TransactionRequest;
import com.fraud.fraud_detections.service.FraudDetectionService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.kafka.receiver.KafkaReceiver;

@Service
@RequiredArgsConstructor
public class TransactionConsumer {

    private final KafkaReceiver<String, TransactionRequest> receiver;
    private final FraudDetectionService fraudService;

    @PostConstruct
    public void consume() {

        receiver.receive()
                .flatMap(record ->
                        fraudService.detect(record.value())
                                .doOnNext(response -> {
                                    if (response.isFraud()) {
                                        System.out.println("🚨 FRAUD DETECTED: " + response);
                                    } else {
                                        System.out.println("✅ SAFE: " + response);
                                    }
                                })
                                .then(Mono.fromRunnable(record.receiverOffset()::acknowledge))
                )
                .doOnError(e -> System.err.println("Kafka Error: " + e.getMessage()))
                .subscribe();
    }
}
