package com.fraud.fraud_detections.metrics;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;
@Component
public class FraudMetrics {

    private final AtomicLong fraud = new AtomicLong();
    private final AtomicLong success = new AtomicLong();

    public void incrementFraud() { fraud.incrementAndGet(); }
    public void incrementSuccess() { success.incrementAndGet(); }
}
