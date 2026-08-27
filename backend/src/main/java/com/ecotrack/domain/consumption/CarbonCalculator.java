package com.ecotrack.domain.consumption;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Calculates operational carbon emissions from consumed electrical energy.
 */
public final class CarbonCalculator {

    private static final int CARBON_SCALE = 4;

    private CarbonCalculator() {
    }

    /**
     * @param energyKwh consumed energy in kilowatt-hours
     * @param emissionFactorKgCo2ePerKwh emission factor in kgCO2e per kWh
     * @return operational emissions in kgCO2e, rounded to four decimal places
     */
    public static BigDecimal calculateKgCo2e(
            BigDecimal energyKwh,
            BigDecimal emissionFactorKgCo2ePerKwh) {
        requireNonNegative(energyKwh, "energyKwh");
        requireNonNegative(emissionFactorKgCo2ePerKwh, "emissionFactorKgCo2ePerKwh");

        return energyKwh
                .multiply(emissionFactorKgCo2ePerKwh)
                .setScale(CARBON_SCALE, RoundingMode.HALF_UP);
    }

    private static void requireNonNegative(BigDecimal value, String name) {
        Objects.requireNonNull(value, name + " must not be null");
        if (value.signum() < 0) {
            throw new IllegalArgumentException(name + " must be greater than or equal to zero");
        }
    }
}