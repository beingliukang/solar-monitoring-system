package com.solar.service;

import com.solar.dao.DeviceDao;
import com.solar.dao.EnergyReadingDao;
import com.solar.dao.RecommendationDao;
import com.solar.dao.StorageStatusDao;
import com.solar.dao.impl.DeviceDaoImpl;
import com.solar.dao.impl.EnergyReadingDaoImpl;
import com.solar.dao.impl.RecommendationDaoImpl;
import com.solar.dao.impl.StorageStatusDaoImpl;
import com.solar.enums.DeviceStatus;
import com.solar.enums.DeviceType;
import com.solar.enums.RecommendationPriority;
import com.solar.enums.RecommendationStatus;
import com.solar.enums.TariffCategory;
import com.solar.model.EnergyDevice;
import com.solar.model.EnergyReading;
import com.solar.model.Recommendation;
import com.solar.model.StorageStatus;
import com.solar.model.TariffPeriod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Smart Energy Planner — Explainable rule-based recommendation engine.
 * Evaluates live photovoltaic production, household loads, battery SoC,
 * hardware connectivity states, and Time-of-Use tariffs to produce actionable insights.
 */
public class RecommendationService {
    private static final Logger logger = LoggerFactory.getLogger(RecommendationService.class);

    private final RecommendationDao recommendationDao;
    private final DeviceDao deviceDao;
    private final EnergyReadingDao energyReadingDao;
    private final StorageStatusDao storageStatusDao;
    private final TariffService tariffService;

    public RecommendationService() {
        this.recommendationDao = new RecommendationDaoImpl();
        this.deviceDao = new DeviceDaoImpl();
        this.energyReadingDao = new EnergyReadingDaoImpl();
        this.storageStatusDao = new StorageStatusDaoImpl();
        this.tariffService = new TariffService();
    }

    public RecommendationService(RecommendationDao recommendationDao, DeviceDao deviceDao,
                                 EnergyReadingDao energyReadingDao, StorageStatusDao storageStatusDao,
                                 TariffService tariffService) {
        this.recommendationDao = recommendationDao;
        this.deviceDao = deviceDao;
        this.energyReadingDao = energyReadingDao;
        this.storageStatusDao = storageStatusDao;
        this.tariffService = tariffService;
    }

    /**
     * Evaluates all rule conditions for a homeowner and persists new recommendations if not already active.
     */
    public List<Recommendation> evaluateRecommendations(Long userId) {
        List<Recommendation> generated = new ArrayList<>();
        List<EnergyDevice> userDevices = deviceDao.findByOwnerId(userId);

        // Fetch active battery storage status
        List<StorageStatus> batteries = storageStatusDao.findByOwnerId(userId);
        StorageStatus primaryBattery = batteries.isEmpty() ? null : batteries.get(0);

        // Fetch current active tariff and peak status
        TariffPeriod activeTariff = tariffService.getCurrentActiveTariff();
        boolean peakApproaching = tariffService.isPeakTariffApproaching(60);

        // Aggregate current telemetry for user
        double currentProduction = 0.0;
        double currentConsumption = 0.0;
        Long primarySolarId = null;

        for (EnergyDevice dev : userDevices) {
            Optional<EnergyReading> latestOpt = energyReadingDao.findLatestByDeviceId(dev.getId());
            if (latestOpt.isPresent()) {
                EnergyReading r = latestOpt.get();
                if (dev.getType() == DeviceType.SOLAR_PANEL) {
                    currentProduction += r.getProductionKw();
                    if (primarySolarId == null) primarySolarId = dev.getId();
                }
                currentConsumption += r.getConsumptionKw();
            }
        }

        double batterySoc = primaryBattery != null ? primaryBattery.getChargePercent() : 75.0;

        // =====================================================================
        // RULE 1: Solar Production Surge -> Charge Battery
        // Trigger: Solar exceeds load significantly and battery is not full
        // =====================================================================
        if (currentProduction > (currentConsumption + 1.2) && batterySoc < 90.0) {
            String ruleCode = "HIGH_SOLAR_CHARGE_BATTERY";
            if (!recommendationDao.hasActiveRuleRecommendation(userId, ruleCode)) {
                double excessKw = currentProduction - currentConsumption;
                double estimatedSaving = Math.round(excessKw * activeTariff.getRatePerKwh() * 2.0 * 100.0) / 100.0;
                Recommendation rec = new Recommendation(
                        null,
                        userId,
                        primaryBattery != null ? primaryBattery.getDeviceId() : primarySolarId,
                        ruleCode,
                        "Solar production is high; charge the battery now.",
                        String.format("Current solar generation (%.2f kW) exceeds household demand by %.2f kW. Directing this surplus to energy storage avoids importing from the grid during high-rate periods.", currentProduction, excessKw),
                        RecommendationPriority.HIGH,
                        "BATTERY",
                        Math.max(0.75, estimatedSaving),
                        RecommendationStatus.NEW,
                        LocalDateTime.now()
                );
                recommendationDao.create(rec);
                generated.add(rec);
            }
        }

        // =====================================================================
        // RULE 2: Peak Tariff Period Approaching or Active -> Load Shedding
        // Trigger: Peak tariff in effect or starting within 60 minutes
        // =====================================================================
        if (activeTariff.getCategory() == TariffCategory.PEAK || peakApproaching) {
            String ruleCode = "PEAK_TARIFF_CURTAILMENT";
            if (!recommendationDao.hasActiveRuleRecommendation(userId, ruleCode)) {
                String title = peakApproaching
                        ? "Peak tariff starts soon; reduce non-essential load."
                        : "Peak tariff is now active; minimize grid reliance.";
                String reason = String.format("Current electricity rate is $%.2f/kWh (%s). Pre-cooling rooms, deferring laundry, or running on battery reserve can lower your monthly bill.",
                        activeTariff.getRatePerKwh(), activeTariff.getName());

                Recommendation rec = new Recommendation(
                        null,
                        userId,
                        null,
                        ruleCode,
                        title,
                        reason,
                        RecommendationPriority.HIGH,
                        "TARIFF",
                        1.45,
                        RecommendationStatus.NEW,
                        LocalDateTime.now()
                );
                recommendationDao.create(rec);
                generated.add(rec);
            }
        }

        // =====================================================================
        // RULE 3: Low Battery Reserve Alert
        // Trigger: Battery State of Charge is below 20%
        // =====================================================================
        if (primaryBattery != null && batterySoc < 20.0) {
            String ruleCode = "LOW_BATTERY_RESERVE";
            if (!recommendationDao.hasActiveRuleRecommendation(userId, ruleCode)) {
                Recommendation rec = new Recommendation(
                        null,
                        userId,
                        primaryBattery.getDeviceId(),
                        ruleCode,
                        "Battery reserve is below 20%; preserve stored energy.",
                        String.format("Storage state of charge dropped to %.1f%% (under the 20%% safety buffer). Essential reserve policy engaged to maintain critical circuits.", batterySoc),
                        RecommendationPriority.HIGH,
                        "BATTERY",
                        0.00,
                        RecommendationStatus.NEW,
                        LocalDateTime.now()
                );
                recommendationDao.create(rec);
                generated.add(rec);
            }
        }

        // =====================================================================
        // RULE 4: Hardware Device Offline or in Maintenance
        // Trigger: Any device registered to the user has OFFLINE status
        // =====================================================================
        for (EnergyDevice dev : userDevices) {
            if (dev.getStatus() == DeviceStatus.OFFLINE) {
                String ruleCode = "DEVICE_OFFLINE_" + dev.getDeviceCode();
                if (!recommendationDao.hasActiveRuleRecommendation(userId, ruleCode)) {
                    Recommendation rec = new Recommendation(
                            null,
                            userId,
                            dev.getId(),
                            ruleCode,
                            String.format("Device %s is offline; schedule maintenance.", dev.getDeviceCode()),
                            String.format("The %s located at '%s' is unreachable and ceased broadcasting telemetry. Contact system administration or submit a maintenance ticket.",
                                    dev.getName(), dev.getLocation()),
                            RecommendationPriority.HIGH,
                            "MAINTENANCE",
                            dev.getCapacityKw() != null ? dev.getCapacityKw() * 0.45 : 2.50,
                            RecommendationStatus.NEW,
                            LocalDateTime.now()
                    );
                    recommendationDao.create(rec);
                    generated.add(rec);
                }
            }
        }

        // =====================================================================
        // RULE 5: High Daylight Generation Opportunity
        // Trigger: Strong solar output during standard or off-peak hours
        // =====================================================================
        if (currentProduction > 3.0 && activeTariff.getCategory() != TariffCategory.PEAK) {
            String ruleCode = "OPTIMIZE_SELF_CONSUMPTION";
            if (!recommendationDao.hasActiveRuleRecommendation(userId, ruleCode)) {
                Recommendation rec = new Recommendation(
                        null,
                        userId,
                        primarySolarId,
                        ruleCode,
                        "Abundant solar energy available; optimal time for major appliances.",
                        String.format("Solar generation is running strong at %.2f kW. Run high-draw appliances like dishwashers, pool pumps, or electric vehicle charging now to maximize free solar self-consumption.", currentProduction),
                        RecommendationPriority.MEDIUM,
                        "EFFICIENCY",
                        0.90,
                        RecommendationStatus.NEW,
                        LocalDateTime.now()
                );
                recommendationDao.create(rec);
                generated.add(rec);
            }
        }

        return recommendationDao.findActiveByUserId(userId);
    }

    public List<Recommendation> getActiveRecommendations(Long userId) {
        return recommendationDao.findActiveByUserId(userId);
    }

    public List<Recommendation> getAllRecommendations(Long userId, int limit) {
        return recommendationDao.findByUserId(userId, limit);
    }

    public List<Recommendation> getRecommendationsByStatus(Long userId, RecommendationStatus status) {
        return recommendationDao.findByUserIdAndStatus(userId, status);
    }

    public boolean dismissRecommendation(Long id, Long userId) {
        return recommendationDao.updateStatus(id, userId, RecommendationStatus.DISMISSED);
    }

    public boolean markViewed(Long id, Long userId) {
        return recommendationDao.updateStatus(id, userId, RecommendationStatus.VIEWED);
    }
}
