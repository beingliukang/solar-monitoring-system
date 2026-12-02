package com.solar.service;

import com.solar.dao.AlertDao;
import com.solar.dao.DeviceDao;
import com.solar.dao.EnergyReadingDao;
import com.solar.dao.MaintenanceTicketDao;
import com.solar.dao.StorageStatusDao;
import com.solar.dao.impl.AlertDaoImpl;
import com.solar.dao.impl.DeviceDaoImpl;
import com.solar.dao.impl.EnergyReadingDaoImpl;
import com.solar.dao.impl.MaintenanceTicketDaoImpl;
import com.solar.dao.impl.StorageStatusDaoImpl;
import com.solar.enums.AlertSeverity;
import com.solar.enums.DeviceStatus;
import com.solar.enums.DeviceType;
import com.solar.enums.TicketSeverity;
import com.solar.enums.TicketStatus;
import com.solar.model.*;
import com.solar.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Business service for Hardware Maintenance Center, diagnostic health scoring,
 * and service ticket lifecycle management.
 */
public class MaintenanceService {
    private static final Logger logger = LoggerFactory.getLogger(MaintenanceService.class);
    private static final DateTimeFormatter CODE_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final MaintenanceTicketDao ticketDao;
    private final DeviceDao deviceDao;
    private final AlertDao alertDao;
    private final EnergyReadingDao energyReadingDao;
    private final StorageStatusDao storageStatusDao;

    public MaintenanceService() {
        this.ticketDao = new MaintenanceTicketDaoImpl();
        this.deviceDao = new DeviceDaoImpl();
        this.alertDao = new AlertDaoImpl();
        this.energyReadingDao = new EnergyReadingDaoImpl();
        this.storageStatusDao = new StorageStatusDaoImpl();
    }

    public MaintenanceService(MaintenanceTicketDao ticketDao, DeviceDao deviceDao, AlertDao alertDao,
                              EnergyReadingDao energyReadingDao, StorageStatusDao storageStatusDao) {
        this.ticketDao = ticketDao;
        this.deviceDao = deviceDao;
        this.alertDao = alertDao;
        this.energyReadingDao = energyReadingDao;
        this.storageStatusDao = storageStatusDao;
    }

    /**
     * Calculates the diagnostic health score (0 to 100) for a physical device.
     */
    public DeviceHealthScore calculateHealthScore(EnergyDevice device) {
        int score = 100;
        int activeAlerts = 0;
        int openTickets = (int) ticketDao.countOpenTicketsByDevice(device.getId());
        LocalDateTime lastTelemetry = null;
        Double performanceRatio = 1.0;

        // 1. Hardware Status Penalty
        if (device.getStatus() == DeviceStatus.OFFLINE) {
            score -= 55;
        } else if (device.getStatus() == DeviceStatus.MAINTENANCE) {
            score -= 30;
        }

        // 2. Alert Penalties
        List<Alert> allAlerts = alertDao.findAllRecent(50);
        for (Alert a : allAlerts) {
            if (device.getId().equals(a.getDeviceId()) && !a.isRead()) {
                activeAlerts++;
                if (a.getSeverity() == AlertSeverity.CRITICAL) {
                    score -= 20;
                } else if (a.getSeverity() == AlertSeverity.WARNING) {
                    score -= 8;
                }
            }
        }

        // 3. Telemetry Recency Penalty
        Optional<EnergyReading> latestReading = energyReadingDao.findLatestByDeviceId(device.getId());
        if (latestReading.isPresent()) {
            lastTelemetry = latestReading.get().getReadingTime();
            if (lastTelemetry.isBefore(LocalDateTime.now().minusHours(24))) {
                score -= 15;
            }
        } else if (device.getStatus() == DeviceStatus.ONLINE) {
            score -= 10;
        }

        // 4. Component-specific Performance
        if (device.getType() == DeviceType.BATTERY) {
            Optional<StorageStatus> ss = storageStatusDao.findByDeviceId(device.getId());
            if (ss.isPresent() && ss.get().getHealthPercent() != null) {
                performanceRatio = ss.get().getHealthPercent() / 100.0;
                if (ss.get().getHealthPercent() < 80.0) {
                    score -= 15;
                }
            }
        } else if (device.getType() == DeviceType.SOLAR_PANEL && latestReading.isPresent()) {
            double actualKw = latestReading.get().getProductionKw();
            double ratedKw = device.getCapacityKw() != null ? device.getCapacityKw() : 5.0;
            performanceRatio = ratedKw > 0 ? Math.min(1.0, actualKw / ratedKw) : 1.0;
        }

        // 5. Open Maintenance Tickets Penalty
        score -= (openTickets * 5);

        return new DeviceHealthScore(
                device.getId(),
                device.getDeviceCode(),
                device.getName(),
                device.getType(),
                device.getLocation(),
                device.getStatus(),
                Math.max(5, Math.min(100, score)),
                activeAlerts,
                openTickets,
                lastTelemetry,
                performanceRatio
        );
    }

    public List<DeviceHealthScore> getAllDeviceHealthScores() {
        List<EnergyDevice> devices = deviceDao.findAll();
        List<DeviceHealthScore> scores = new ArrayList<>();
        for (EnergyDevice dev : devices) {
            scores.add(calculateHealthScore(dev));
        }
        // Order by health score ascending (most critical devices first)
        scores.sort(Comparator.comparingInt(DeviceHealthScore::getHealthScore));
        return scores;
    }

    public Optional<DeviceHealthScore> getDeviceHealthScore(Long deviceId) {
        return deviceDao.findById(deviceId).map(this::calculateHealthScore);
    }

    public List<MaintenanceTicket> getTickets(TicketStatus status, TicketSeverity severity) {
        return ticketDao.findAll(status, severity);
    }

    public Optional<MaintenanceTicket> getTicketById(Long id) {
        return ticketDao.findById(id);
    }

    public List<MaintenanceTicket> getTicketsForDevice(Long deviceId) {
        return ticketDao.findByDeviceId(deviceId);
    }

    public MaintenanceTicket createTicket(Long deviceId, String title, TicketSeverity severity,
                                          String description, String assignedTo) {
        ValidationUtil.validateMaintenanceTicket(title, description, assignedTo);

        Optional<EnergyDevice> devOpt = deviceDao.findById(deviceId);
        if (devOpt.isEmpty()) {
            throw new IllegalArgumentException("Invalid hardware device ID specified.");
        }

        String ticketCode = generateTicketCode();
        MaintenanceTicket ticket = new MaintenanceTicket(
                null,
                ticketCode,
                deviceId,
                title.trim(),
                severity != null ? severity : TicketSeverity.MEDIUM,
                description.trim(),
                assignedTo.trim(),
                TicketStatus.OPEN,
                LocalDateTime.now(),
                LocalDateTime.now(),
                null
        );

        ticketDao.create(ticket);
        logger.info("Created maintenance ticket: {} for device ID: {}", ticketCode, deviceId);
        return ticket;
    }

    public boolean updateTicketStatus(Long ticketId, TicketStatus status) {
        if (ticketId == null || status == null) return false;
        return ticketDao.updateStatus(ticketId, status);
    }

    public boolean updateTicket(Long ticketId, String title, TicketSeverity severity,
                                String description, String assignedTo, TicketStatus status) {
        ValidationUtil.validateMaintenanceTicket(title, description, assignedTo);
        Optional<MaintenanceTicket> opt = ticketDao.findById(ticketId);
        if (opt.isEmpty()) return false;

        MaintenanceTicket t = opt.get();
        t.setTitle(title.trim());
        t.setSeverity(severity != null ? severity : TicketSeverity.MEDIUM);
        t.setDescription(description.trim());
        t.setAssignedTo(assignedTo.trim());
        t.setStatus(status != null ? status : TicketStatus.OPEN);

        return ticketDao.update(t);
    }

    public long getOpenTicketCount() {
        return ticketDao.countOpenTickets();
    }

    private String generateTicketCode() {
        String datePart = LocalDate.now().format(CODE_DATE_FMT);
        int randNum = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "TCK-" + datePart + "-" + randNum;
    }
}
