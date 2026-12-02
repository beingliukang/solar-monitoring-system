package com.solar.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for financial savings and sustainability calculation logic.
 */
public class SustainabilityCalculationTest {

    @Test
    @DisplayName("Should accurately calculate solar financial savings")
    void testSolarSavingsCalculation() {
        // Solar generated = 10.0 kWh, consumption = 6.0 kWh, tariff = $0.20
        // Self-consumed = min(10.0, 6.0) = 6.0 kWh * $0.20 = $1.20
        double savings = SustainabilityService.calculateSolarSavings(10.0, 6.0, 0.20);
        assertEquals(1.20, savings, 0.001);

        // Generation less than consumption: solar = 4.0 kWh, consumption = 8.0 kWh, tariff = $0.25
        // Self-consumed = min(4.0, 8.0) = 4.0 kWh * $0.25 = $1.00
        double savings2 = SustainabilityService.calculateSolarSavings(4.0, 8.0, 0.25);
        assertEquals(1.00, savings2, 0.001);

        // Zero solar generation
        double savingsZero = SustainabilityService.calculateSolarSavings(0.0, 5.0, 0.18);
        assertEquals(0.00, savingsZero, 0.001);
    }

    @Test
    @DisplayName("Should accurately calculate self-consumption ratio percentage")
    void testSelfConsumptionPercentage() {
        // Solar generated = 20.0 kWh, consumption = 15.0 kWh -> 15.0 / 20.0 = 75.0%
        double pct = SustainabilityService.calculateSelfConsumptionPercentage(20.0, 15.0);
        assertEquals(75.0, pct, 0.1);

        // Consumption exceeds generation -> 100% of solar used locally
        double pctFull = SustainabilityService.calculateSelfConsumptionPercentage(10.0, 18.0);
        assertEquals(100.0, pctFull, 0.1);

        // Zero generation -> 0.0%
        double pctZero = SustainabilityService.calculateSelfConsumptionPercentage(0.0, 10.0);
        assertEquals(0.0, pctZero, 0.1);
    }

    @Test
    @DisplayName("Should accurately calculate avoided CO2 emissions using standard EPA factor")
    void testCo2AvoidedCalculation() {
        // Factor = 0.385 kg CO2 per kWh
        // 100 kWh -> 38.5 kg CO2 avoided
        double co2 = SustainabilityService.calculateCo2Avoided(100.0);
        assertEquals(38.50, co2, 0.01);

        // 32.5 kWh -> 32.5 * 0.385 = 12.51 kg CO2 avoided
        double co2Small = SustainabilityService.calculateCo2Avoided(32.5);
        assertEquals(12.51, co2Small, 0.05);

        // 0 kWh
        assertEquals(0.00, SustainabilityService.calculateCo2Avoided(0.0), 0.001);
    }
}
