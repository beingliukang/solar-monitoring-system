package com.solar.service;

import com.solar.dao.AlertDao;
import com.solar.dao.DeviceDao;
import com.solar.dao.EnergyReadingDao;
import com.solar.dao.MaintenanceTicketDao;
import com.solar.dao.StorageStatusDao;
import com.solar.enums.AlertSeverity;
import com.solar.enums.DeviceStatus;
import com.solar.enums.DeviceType;
import com.solar.enums.TicketSeverity;
import com.solar.enums.TicketStatus;
import com.solar.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying algorithmic device health scoring and ticket management.
 */
public class MaintenanceServiceTest {

    private MaintenanceService maintenanceService;
    private List<Alert> mockAlerts;
    private List<EnergyReading> mockReadings;
    private long openTicketsCount = 0;

    @BeforeEach
    void setUp() {
        mockAlerts = new ArrayList<>();
        mockReadings = new ArrayList<>();
        openTicketsCount = 0;

        MaintenanceTicketDao mockTicketDao = new MaintenanceTicketDao() {
            @Override public boolean create(MaintenanceTicket t) { return true; }
            @Override public Optional<MaintenanceTicket> findById(Long id) { return Optional.empty(); }
            @Override public Optional<MaintenanceTicket> findByCode(String code) { return Optional.empty(); }
            @Override public List<MaintenanceTicket> findAll(TicketStatus s, TicketSeverity sv) { return Collections.emptyList(); }
            @Override public List<MaintenanceTicket> findByDeviceId(Long deviceId) { return Collections.emptyList(); }
            @Override public boolean update(MaintenanceTicket t) { return true; }
            @Override public boolean updateStatus(Long id, TicketStatus s) { return true; }
            @Override public long countOpenTickets() { return openTicketsCount; }
            @Override public long countOpenTicketsByDevice(Long deviceId) { return openTicketsCount; }
        };

        DeviceDao mockDeviceDao = new DeviceDao() {
            @Override public Optional<EnergyDevice> findById(Long id) { return Optional.empty(); }
            @Override public Optional<EnergyDevice> findByCode(String code) { return Optional.empty(); }
            @Override public List<EnergyDevice> findAll() { return Collections.emptyList(); }
            @Override public List<EnergyDevice> findByOwnerId(Long ownerId) { return Collections.emptyList(); }
            @Override public List<EnergyDevice> findByType(DeviceType type) { return Collections.emptyList(); }
            @Override public boolean create(EnergyDevice d) { return true; }
            @Override public boolean update(EnergyDevice d) { return true; }
            @Override public boolean updateStatus(Long id, DeviceStatus s) { return true; }
            @Override public boolean delete(Long id) { return true; }
            @Override public long countActiveDevices() { return 1; }
            @Override public long countTotalDevices() { return 1; }
        };

        AlertDao mockAlertDao = new AlertDao() {
            @Override public boolean create(Alert a) { return true; }
            @Override public List<Alert> findByUserId(Long u, int l) { return Collections.emptyList(); }
            @Override public List<Alert> findUnreadByUserId(Long u) { return Collections.emptyList(); }
            @Override public int countUnreadByUserId(Long u) { return 0; }
            @Override public boolean markAsRead(Long a, Long u) { return true; }
            @Override public boolean markAllAsRead(Long u) { return true; }
            @Override public List<Alert> findAllRecent(int l) { return mockAlerts; }
        };

        EnergyReadingDao mockReadingDao = new EnergyReadingDao() {
            @Override public boolean insert(EnergyReading r) { return true; }
            @Override public Optional<EnergyReading> findLatestByDeviceId(Long d) { return mockReadings.isEmpty() ? Optional.empty() : Optional.of(mockReadings.get(0)); }
            @Override public List<EnergyReading> findRecentByDeviceId(Long d, int l) { return mockReadings; }
            @Override public List<EnergyReading> findByDeviceIdAndDateRange(Long d, LocalDateTime s, LocalDateTime e) { return Collections.emptyList(); }
            @Override public List<Map<String, Object>> getAggregatedByHour(Long o, Long d, LocalDateTime s, LocalDateTime e) { return Collections.emptyList(); }
            @Override public List<Map<String, Object>> getAggregatedByDay(Long o, Long d, LocalDateTime s, LocalDateTime e) { return Collections.emptyList(); }
            @Override public Map<String, Object> getSystemSummaryToday() { return Collections.emptyMap(); }
            @Override public Map<String, Object> getHomeownerSummaryToday(Long o) { return Collections.emptyMap(); }
            @Override public List<Map<String, Object>> getConsumptionReport(Long o, LocalDateTime s, LocalDateTime e) { return Collections.emptyList(); }
        };

        StorageStatusDao mockStorageDao = new StorageStatusDao() {
            @Override public boolean upsert(StorageStatus ss) { return true; }
            @Override public Optional<StorageStatus> findByDeviceId(Long deviceId) { return Optional.empty(); }
            @Override public List<StorageStatus> findByOwnerId(Long ownerId) { return Collections.emptyList(); }
        };

        this.maintenanceService = new MaintenanceService(mockTicketDao, mockDeviceDao, mockAlertDao, mockReadingDao, mockStorageDao);
    }

    @Test
    @DisplayName("Online device with fresh telemetry and zero alerts should have Excellent health score")
    void testHealthyDeviceScore() {
        EnergyDevice panel = new SolarPanel(1L, "DEV-SP-001", "Rooftop Panel A", "Roof", DeviceStatus.ONLINE, 6.0, 2L, LocalDate.now());
        mockReadings.add(new EnergyReading(1L, 1L, LocalDateTime.now().minusMinutes(5), 5.2, 1.2, 80.0));

        DeviceHealthScore score = maintenanceService.calculateHealthScore(panel);
        assertTrue(score.getHealthScore() >= 90, "Expected score >= 90, got: " + score.getHealthScore());
        assertEquals("Excellent", score.getGrade());
    }

    @Test
    @DisplayName("Offline device should suffer major penalty and fall into Critical condition")
    void testOfflineDevicePenalty() {
        EnergyDevice offlineDevice = new SolarPanel(10L, "DEV-SP-004", "Aux Array", "Ground", DeviceStatus.OFFLINE, 3.5, 4L, LocalDate.now());
        mockReadings.add(new EnergyReading(2L, 10L, LocalDateTime.now().minusHours(30), 0.0, 0.0, 0.0));

        DeviceHealthScore score = maintenanceService.calculateHealthScore(offlineDevice);
        assertTrue(score.getHealthScore() < 50, "Expected score < 50 for offline unit with stale telemetry, got: " + score.getHealthScore());
        assertEquals("Critical", score.getGrade());
    }

    @Test
    @DisplayName("Unresolved critical alert should deduct 20 points from health score")
    void testCriticalAlertDeduction() {
        EnergyDevice dev = new SolarPanel(1L, "DEV-SP-001", "Rooftop Panel", "Roof", DeviceStatus.ONLINE, 6.0, 2L, LocalDate.now());
        mockReadings.add(new EnergyReading(1L, 1L, LocalDateTime.now().minusMinutes(10), 5.0, 1.0, 80.0));

        mockAlerts.add(new Alert(1L, 2L, 1L, AlertSeverity.CRITICAL, "Inverter sync fault", false, LocalDateTime.now().minusHours(1)));

        DeviceHealthScore score = maintenanceService.calculateHealthScore(dev);
        assertEquals(80, score.getHealthScore());
        assertEquals("Good", score.getGrade());
    }
}
