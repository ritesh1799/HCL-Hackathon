package com.fraud.fraud_detections.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRequest {
    private String userId;
    private Double amount;
    private String location;
    private Long timestamp;
    private String city;
    private String country;
    private double latitude;
    private double longitude;

}