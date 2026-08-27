package com.ecotrack.domain.consumption;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class CarbonCalculatorTest {

    @Test
    void calculatesEmissionsFromEnergyAndEmissionFactor() {
        var carbonKgCo2e = CarbonCalculator.calculateKgCo2e(
                new BigDecimal("12.5"),
                new BigDecimal("0.056"));

        assertThat(carbonKgCo2e).isEqualByComparingTo("0.7000");
    }

    @Test
    void roundsEmissionsToDatabasePrecision() {
        var carbonKgCo2e = CarbonCalculator.calculateKgCo2e(
                BigDecimal.ONE,
                new BigDecimal("0.12345"));

        assertThat(carbonKgCo2e).isEqualByComparingTo("0.1235");
    }

    @Test
    void rejectsNegativeValues() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                CarbonCalculator.calculateKgCo2e(new BigDecimal("-1"), BigDecimal.ONE));
        assertThatIllegalArgumentException().isThrownBy(() ->
                CarbonCalculator.calculateKgCo2e(BigDecimal.ONE, new BigDecimal("-0.1")));
    }

    @Test
    void rejectsMissingValues() {
        assertThatNullPointerException().isThrownBy(() ->
                CarbonCalculator.calculateKgCo2e(null, BigDecimal.ONE));
        assertThatNullPointerException().isThrownBy(() ->
                CarbonCalculator.calculateKgCo2e(BigDecimal.ONE, null));
    }
}