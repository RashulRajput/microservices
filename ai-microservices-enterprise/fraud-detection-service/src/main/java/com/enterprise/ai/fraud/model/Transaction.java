package com.enterprise.ai.fraud.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Represents a financial transaction to be evaluated for fraud.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    private String transactionId;
    private String userId;
    private String merchantId;
    private BigDecimal amount;
    private String currency;
    private String ipAddress;
    private String deviceId;
    private double latitude;
    private double longitude;
    private Instant timestamp;
    private String paymentMethod;   // CARD, WALLET, BANK_TRANSFER
    private boolean isInternational;
}
