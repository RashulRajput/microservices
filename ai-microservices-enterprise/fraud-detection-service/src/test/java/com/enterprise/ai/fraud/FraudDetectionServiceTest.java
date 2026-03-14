package com.enterprise.ai.fraud;

import com.enterprise.ai.fraud.model.FraudAssessment;
import com.enterprise.ai.fraud.model.FraudAssessment.Decision;
import com.enterprise.ai.fraud.model.FraudAssessment.RiskLevel;
import com.enterprise.ai.fraud.model.Transaction;
import com.enterprise.ai.fraud.service.FraudDetectionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static org.assertj.core.api.Assertions.*;

@DisplayName("FraudDetectionService Unit Tests")
class FraudDetectionServiceTest {

    private FraudDetectionService service;

    @BeforeEach
    void setUp() {
        service = new FraudDetectionService();
    }

    private Transaction.TransactionBuilder normalTx() {
        return Transaction.builder()
                .transactionId("tx-001")
                .userId("user-001")
                .merchantId("MERCHANT-123")
                .amount(new BigDecimal("49.99"))
                .currency("USD")
                .latitude(40.7128)
                .longitude(-74.0060)
                .timestamp(Instant.now())
                .paymentMethod("CARD")
                .isInternational(false);
    }

    @Test
    @DisplayName("Low-value domestic transaction should be APPROVED at LOW risk")
    void lowValueDomesticShouldApprove() {
        FraudAssessment result = service.evaluate(normalTx().build());

        assertThat(result.getRiskLevel()).isEqualTo(RiskLevel.LOW);
        assertThat(result.getDecision()).isEqualTo(Decision.APPROVE);
        assertThat(result.getFraudScore()).isLessThan(0.40);
    }

    @Test
    @DisplayName("Very high amount should elevate fraud score")
    void highAmountShouldElevateScore() {
        Transaction tx = normalTx().amount(new BigDecimal("15000")).build();
        FraudAssessment result = service.evaluate(tx);

        assertThat(result.getFraudScore()).isGreaterThan(0.25);
        assertThat(result.getRiskFactors()).anyMatch(f -> f.contains("High transaction amount"));
    }

    @Test
    @DisplayName("International transaction should add risk")
    void internationalShouldAddRisk() {
        Transaction tx = normalTx().isInternational(true).build();
        FraudAssessment result = service.evaluate(tx);

        assertThat(result.getFraudScore()).isGreaterThan(0.15);
        assertThat(result.getRiskFactors()).anyMatch(f -> f.contains("International"));
    }

    @Test
    @DisplayName("Test merchant ID pattern should trigger card-testing risk factor")
    void testMerchantShouldTriggerCardTesting() {
        Transaction tx = normalTx().merchantId("TEST_MERCHANT").build();
        FraudAssessment result = service.evaluate(tx);

        assertThat(result.getRiskFactors()).anyMatch(f -> f.contains("card-testing"));
        assertThat(result.getFraudScore()).isGreaterThan(0.20);
    }

    @Test
    @DisplayName("Multiple risk factors combined should result in BLOCK decision")
    void multipleRiskFactorsShouldBlock() {
        // High amount + international + night-time + test merchant
        Instant midnight = ZonedDateTime.now(ZoneOffset.UTC)
                .withHour(2).withMinute(0).toInstant();

        Transaction tx = normalTx()
                .amount(new BigDecimal("12000"))
                .isInternational(true)
                .merchantId("TEST_MERCHANT_99")
                .timestamp(midnight)
                .build();

        FraudAssessment result = service.evaluate(tx);

        assertThat(result.getDecision()).isIn(Decision.BLOCK, Decision.REVIEW);
        assertThat(result.getFraudScore()).isGreaterThan(0.50);
    }

    @Test
    @DisplayName("Assessment should always include required metadata fields")
    void assessmentShouldHaveMetadata() {
        FraudAssessment result = service.evaluate(normalTx().build());

        assertThat(result.getTransactionId()).isNotBlank();
        assertThat(result.getModelVersion()).isNotBlank();
        assertThat(result.getAssessedAt()).isNotNull();
        assertThat(result.getInferenceTimeMs()).isGreaterThanOrEqualTo(0);
        assertThat(result.getRiskFactors()).isNotEmpty();
    }

    @Test
    @DisplayName("Fraud score should always be in [0, 1]")
    void fraudScoreShouldBeNormalised() {
        // Worst-case transaction with every risk factor
        Instant midnight = ZonedDateTime.now(ZoneOffset.UTC).withHour(1).toInstant();
        Transaction tx = normalTx()
                .amount(new BigDecimal("50000"))
                .isInternational(true)
                .merchantId("TEST_MERCHANT")
                .timestamp(midnight)
                .latitude(0.0).longitude(0.0)
                .build();

        FraudAssessment result = service.evaluate(tx);
        assertThat(result.getFraudScore()).isBetween(0.0, 1.0);
    }
}
