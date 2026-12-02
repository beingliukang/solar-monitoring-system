package com.solar.service;

import com.solar.dao.DeviceDao;
import com.solar.dao.EnergyReadingDao;
import com.solar.dao.RecommendationDao;
import com.solar.dao.StorageStatusDao;
import com.solar.enums.DeviceStatus;
import com.solar.enums.DeviceType;
import com.solar.enums.RecommendationPriority;
import com.solar.enums.RecommendationStatus;
import com.solar.enums.TariffCategory;
import com.solar.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying the explainable rule engine of the Smart Energy Planner.
 */
public class RecommendationEngineTest {

    private List<Recommendation> persistedRecommendations;
    private List<EnergyDevice> devices;
    private Map<Long, EnergyReading> latestReadings;
    private List<StorageStatus> batteryStatuses;
    private TariffPeriod currentTariff;
    private RecommendationService recommendationService;

    @BeforeEach
    void setUp() {
        persistedRecommendations = new ArrayList<>();
        devices = new ArrayList<>();
        latestReadings = new HashMap<>();
        batteryStatuses = new ArrayList<>();
        currentTariff = new TariffPeriod(1L, "Daytime Standard", LocalTime.of(8, 0), LocalTime.of(16, 0),
                0.1800, TariffCategory.STANDARD, true, LocalDateTime.now());

        RecommendationDao mockRecDao = new RecommendationDao() {
            @Override public boolean create(Recommendation r) { persistedRecommendations.add(r); return true; }
            @Override public Optional<Recommendation> findById(Long id) { return Optional.empty(); }
            @Override public List<Recommendation> findByUserId(Long userId, int limit) { return persistedRecommendations; }
            @Override public List<Recommendation> findByUserIdAndStatus(Long userId, RecommendationStatus status) { return persistedRecommendations; }
            @Override public List<Recommendation> findActiveByUserId(Long userId) { return persistedRecommendations; }
            @Override public boolean updateStatus(Long id, Long userId, RecommendationStatus status) { return true; }
            @Override public boolean hasActiveRuleRecommendation(Long userId, String ruleCode) {
                return persistedRecommendations.stream().anyMatch(r -> r.getRuleCode().equals(ruleCode) && r.getStatus() != RecommendationStatus.DISMISSED);
            }
            @Override public boolean delete(Long id) { return true; }
        };

        DeviceDao mockDeviceDao = new DeviceDao() {
            @Override public Optional<EnergyDevice> findById(Long id) { return devices.stream().filter(d -> d.getId().equals(id)).findFirst(); }
            @Override public Optional<EnergyDevice> findByCode(String code) { return devices.stream().filter(d -> d.getDeviceCode().equals(code)).findFirst(); }
            @Override public List<EnergyDevice> findAll() { return devices; }
            @Override public List<EnergyDevice> findByOwnerId(Long ownerId) { return devices; }
            @Override public List<EnergyDevice> findByType(DeviceType type) { return devices; }
            @Override public boolean create(EnergyDevice device) { return true; }
            @Override public boolean update(EnergyDevice device) { return true; }
            @Override public boolean updateStatus(Long deviceId, DeviceStatus status) { return true; }
            @Override public boolean delete(Long id) { return true; }
            @Override public long countActiveDevices() { return 1; }
            @Override public long countTotalDevices() { return 1; }
        };

        EnergyReadingDao mockReadingDao = new EnergyReadingDao() {
            @Override public boolean insert(EnergyReading reading) { return true; }
            @Override public Optional<EnergyReading> findLatestByDeviceId(Long deviceId) { return Optional.ofNullable(latestReadings.get(deviceId)); }
            @Override public List<EnergyReading> findRecentByDeviceId(Long deviceId, int limit) { return Collections.emptyList(); }
            @Override public List<EnergyReading> findByDeviceIdAndDateRange(Long deviceId, LocalDateTime s, LocalDateTime e) { return Collections.emptyList(); }
            @Override public List<Map<String, Object>> getAggregatedByHour(Long o, Long d, LocalDateTime s, LocalDateTime e) { return Collections.emptyList(); }
            @Override public List<Map<String, Object>> getAggregatedByDay(Long o, Long d, LocalDateTime s, LocalDateTime e) { return Collections.emptyList(); }
            @Override public Map<String, Object> getSystemSummaryToday() { return Collections.emptyMap(); }
            @Override public Map<String, Object> getHomeownerSummaryToday(Long o) { return Collections.emptyMap(); }
            @Override public List<Map<String, Object>> getConsumptionReport(Long o, LocalDateTime s, LocalDateTime e) { return Collections.emptyList(); }
        };

        StorageStatusDao mockStorageDao = new StorageStatusDao() {
            @Override public boolean upsert(StorageStatus ss) { return true; }
            @Override public Optional<StorageStatus> findByDeviceId(Long deviceId) { return batteryStatuses.stream().filter(b -> b.getDeviceId().equals(deviceId)).findFirst(); }
            @Override public List<StorageStatus> findByOwnerId(Long ownerId) { return batteryStatuses; }
        };

        TariffService mockTariffService = new TariffService(null) {
            @Override public TariffPeriod getCurrentActiveTariff() { return currentTariff; }
            @Override public boolean isPeakTariffApproaching(int withinMinutes) { return currentTariff.getCategory() == TariffCategory.PEAK; }
        };

        this.recommendationService = new RecommendationService(mockRecDao, mockDeviceDao, mockReadingDao, mockStorageDao, mockTariffService);
    }

    @Test
    @DisplayName("Rule 1: Should trigger battery charging advice when solar production surge occurs")
    void testRule1_HighSolarChargeBattery() {
        EnergyDevice panel = new SolarPanel(1L, "DEV-SP-001", "Rooftop Solar", "Roof", DeviceStatus.ONLINE, 6.0, 2L, LocalDate.now());
        EnergyDevice battery = new Battery(2L, "DEV-BAT-001", "PowerVault L1", "Garage", DeviceStatus.ONLINE, 13.5, 2L, LocalDate.now());
        devices.add(panel);
        devices.add(battery);

        // High production: 5.5 kW vs 1.2 kW consumption (surplus = 4.3 kW > 1.2 kW threshold)
        latestReadings.put(1L, new EnergyReading(1L, 1L, LocalDateTime.now(), 5.5, 1.2, 70.0));
        batteryStatuses.add(new StorageStatus(1L, 2L, 70.0, "IDLE", 98.0, LocalDateTime.now()));

        List<Recommendation> recs = recommendationService.evaluateRecommendations(2L);
        Optional<Recommendation> match = recs.stream().filter(r -> r.getRuleCode().equals("HIGH_SOLAR_CHARGE_BATTERY")).findFirst();

        assertTrue(match.isPresent(), "Expected Rule 1 recommendation to be generated");
        assertEquals(RecommendationPriority.HIGH, match.get().getPriority());
        assertEquals("BATTERY", match.get().getCategory());
        assertTrue(match.get().getTitle().contains("Solar production is high"));
        assertTrue(match.get().getEstimatedSavings() > 0.0, "Expected non-zero cost-saving impact");
    }

    @Test
    @DisplayName("Rule 2: Should trigger load curtailment advice when peak tariff is active")
    void testRule2_PeakTariffCurtailment() {
        currentTariff = new TariffPeriod(2L, "Evening Peak", LocalTime.of(14, 0), LocalTime.of(20, 0),
                0.3200, TariffCategory.PEAK, true, LocalDateTime.now());

        List<Recommendation> recs = recommendationService.evaluateRecommendations(2L);
        Optional<Recommendation> match = recs.stream().filter(r -> r.getRuleCode().equals("PEAK_TARIFF_CURTAILMENT")).findFirst();

        assertTrue(match.isPresent(), "Expected Rule 2 peak tariff recommendation to be generated");
        assertEquals(RecommendationPriority.HIGH, match.get().getPriority());
        assertEquals("TARIFF", match.get().getCategory());
        assertTrue(match.get().getTitle().contains("Peak tariff"));
    }

    @Test
    @DisplayName("Rule 3: Should trigger preservation warning when battery reserve is below 20%")
    void testRule3_LowBatteryReserve() {
        EnergyDevice battery = new Battery(2L, "DEV-BAT-001", "PowerVault L1", "Garage", DeviceStatus.ONLINE, 13.5, 2L, LocalDate.now());
        devices.add(battery);
        batteryStatuses.add(new StorageStatus(1L, 2L, 18.0, "DISCHARGING", 95.0, LocalDateTime.now()));

        List<Recommendation> recs = recommendationService.evaluateRecommendations(2L);
        Optional<Recommendation> match = recs.stream().filter(r -> r.getRuleCode().equals("LOW_BATTERY_RESERVE")).findFirst();

        assertTrue(match.isPresent(), "Expected Rule 3 low battery recommendation to be generated");
        assertEquals(RecommendationPriority.HIGH, match.get().getPriority());
        assertEquals("BATTERY", match.get().getCategory());
        assertTrue(match.get().getTitle().contains("Battery reserve is below 20%"));
    }

    @Test
    @DisplayName("Rule 4: Should trigger maintenance advice when any device is offline")
    void testRule4_DeviceOfflineMaintenance() {
        EnergyDevice offlinePanel = new SolarPanel(10L, "DEV-SP-004", "Aux Tracker Array", "Ground", DeviceStatus.OFFLINE, 3.5, 2L, LocalDate.now());
        devices.add(offlinePanel);

        List<Recommendation> recs = recommendationService.evaluateRecommendations(2L);
        Optional<Recommendation> match = recs.stream().filter(r -> r.getRuleCode().equals("DEVICE_OFFLINE_DEV-SP-004")).findFirst();

        assertTrue(match.isPresent(), "Expected Rule 4 offline hardware recommendation to be generated");
        assertEquals(RecommendationPriority.HIGH, match.get().getPriority());
        assertEquals("MAINTENANCE", match.get().getCategory());
        assertTrue(match.get().getTitle().contains("Device DEV-SP-004 is offline"));
    }
}
