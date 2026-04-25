package com.fraud.fraud_detections.kafka;


import com.fraud.fraud_detections.dto.TransactionRequest;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.kafka.sender.KafkaSender;
import reactor.kafka.sender.SenderRecord;

@Service
@RequiredArgsConstructor
public class TransactionProducer {

    private static final String TOPIC = "transactions";

    private final KafkaSender<String, TransactionRequest> sender;

    public Mono<Void> send(TransactionRequest tx) {

        return sender.send(
                        Mono.just(SenderRecord.create(
                                new ProducerRecord<>(TOPIC, tx.getUserId(), tx),
                                null
                        ))
                )
                .doOnError(e -> System.err.println("Kafka Send Error: " + e.getMessage()))
                .then(); // completes after send
    }
}