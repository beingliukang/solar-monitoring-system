package com.solar.service;

import com.solar.dao.EnergyReadingDao;
import com.solar.dao.EnergySummaryDao;
import com.solar.dao.impl.EnergyReadingDaoImpl;
import com.solar.dao.impl.EnergySummaryDaoImpl;
import com.solar.model.EnergySummary;
import com.solar.model.TariffPeriod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Business service calculating financial savings, grid dependencies,
 * self-consumption efficiency, and environmental sustainability metrics.
 */
public class SustainabilityService {
    private static final Logger logger = LoggerFactory.getLogger(SustainabilityService.class);

    // Standard EPA Emissions Factor: 0.385 kg CO2 per clean kWh generated
    public static final double CO2_KG_PER_KWH = 0.385;
    // Average mature tree absorbs ~21.77 kg of CO2 per year
    public static final double CO2_KG_PER_TREE_YEAR = 21.77;
    // Average passenger vehicle emits ~0.25 kg CO2 per km driven (4 km per kg avoided)
    public static final double KM_DRIVEN_PER_KG_CO2 = 4.0;

    private final EnergySummaryDao energySummaryDao;
    private final EnergyReadingDao energyReadingDao;
    private final TariffService tariffService;

    public SustainabilityService() {
        this.energySummaryDao = new EnergySummaryDaoImpl();
        this.energyReadingDao = new EnergyReadingDaoImpl();
        this.tariffService = new TariffService();
    }

    public SustainabilityService(EnergySummaryDao energySummaryDao, EnergyReadingDao energyReadingDao, TariffService tariffService) {
        this.energySummaryDao = energySummaryDao;
        this.energyReadingDao = energyReadingDao;
        this.tariffService = tariffService;
    }

    /**
     * Retrieves daily energy summaries for an owner over a specified past duration (e.g., 7 or 30 days).
     */
    public List<EnergySummary> getDailySummaries(Long ownerId, int days) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(days - 1);
        return energySummaryDao.findByOwnerAndDateRange(ownerId, start, end);
    }

    /**
     * Retrieves daily energy summaries for a custom date range.
     */
    public List<EnergySummary> getSummariesByRange(Long ownerId, LocalDate startDate, LocalDate endDate) {
        return energySummaryDao.findByOwnerAndDateRange(ownerId, startDate, endDate);
    }

    /**
     * Calculates aggregate totals and averages for a date range.
     */
    public Map<String, Object> getSustainabilityTotals(Long ownerId, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> totals = energySummaryDao.getTotalsByOwnerAndRange(ownerId, startDate, endDate);

        double totalCo2 = (double) totals.getOrDefault("totalCo2Kg", 0.0);
        double equivalentTrees = Math.round((totalCo2 / CO2_KG_PER_TREE_YEAR) * 10.0) / 10.0;
        double equivalentKm = Math.round(totalCo2 * KM_DRIVEN_PER_KG_CO2);

        totals.put("equivalentTrees", equivalentTrees);
        totals.put("equivalentKmDriven", (int) equivalentKm);
        totals.put("disclaimer", "All calculations and environmental figures are estimated based on real-time and simulated telemetry.");

        return totals;
    }

    /**
     * Prepares dual dataset arrays formatted for Chart.js rendering (7-day and 30-day).
     */
    public Map<String, Object> prepareChartDatasets(List<EnergySummary> summaries) {
        List<String> labels = new ArrayList<>();
        List<Double> solarSeries = new ArrayList<>();
        List<Double> gridSeries = new ArrayList<>();
        List<Double> savingsSeries = new ArrayList<>();
        List<Double> co2Series = new ArrayList<>();

        for (EnergySummary s : summaries) {
            labels.add(s.getSummaryDate().toString());
            solarSeries.add(s.getSolarGeneratedKwh());
            gridSeries.add(s.getGridConsumedKwh());
            savingsSeries.add(s.getEstimatedSavings());
            co2Series.add(s.getCo2AvoidedKg());
        }

        Map<String, Object> chartData = new HashMap<>();
        chartData.put("labels", labels);
        chartData.put("solarData", solarSeries);
        chartData.put("gridData", gridSeries);
        chartData.put("savingsData", savingsSeries);
        chartData.put("co2Data", co2Series);
        return chartData;
    }

    /**
     * Helper calculation method for computing savings from solar and grid consumption.
     */
    public static double calculateSolarSavings(double solarKwh, double consumptionKwh, double tariffRate) {
        double selfConsumed = Math.min(solarKwh, consumptionKwh);
        return Math.round(selfConsumed * tariffRate * 100.0) / 100.0;
    }

    /**
     * Helper calculation method for self-consumption percentage.
     */
    public static double calculateSelfConsumptionPercentage(double solarKwh, double consumptionKwh) {
        if (solarKwh <= 0.0) return 0.0;
        double selfConsumed = Math.min(solarKwh, consumptionKwh);
        return Math.min(100.0, Math.round((selfConsumed / solarKwh) * 100.0 * 10.0) / 10.0);
    }

    /**
     * Helper calculation method for CO2 avoided in kilograms.
     */
    public static double calculateCo2Avoided(double solarKwh) {
        return Math.round(solarKwh * CO2_KG_PER_KWH * 100.0) / 100.0;
    }
}
