package com.fraud.fraud_detections.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FraudResponse {

    private boolean fraud;

    private String transactionId;

    private List<String> rules;

    private String message;

    private Instant processedAt;
}
