package com.solar.servlet;

import com.solar.enums.DeviceStatus;
import com.solar.enums.TicketSeverity;
import com.solar.enums.TicketStatus;
import com.solar.exception.ValidationException;
import com.solar.model.*;
import com.solar.service.DeviceService;
import com.solar.service.EnergyService;
import com.solar.service.MaintenanceService;
import com.solar.util.Constants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Controller for the Device Maintenance Center, health score auditing, and service ticketing.
 */
@WebServlet(name = "MaintenanceAdminServlet", urlPatterns = "/admin/maintenance")
public class MaintenanceAdminServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(MaintenanceAdminServlet.class);

    private MaintenanceService maintenanceService;
    private DeviceService deviceService;
    private EnergyService energyService;

    @Override
    public void init() {
        this.maintenanceService = new MaintenanceService();
        this.deviceService = new DeviceService();
        this.energyService = new EnergyService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        // Subaction: Device Detail View
        if ("detail".equalsIgnoreCase(action)) {
            handleDeviceDetail(req, resp);
            return;
        }

        // 1. Filter parameters for tickets
        String statusStr = req.getParameter("status");
        String severityStr = req.getParameter("severity");

        TicketStatus statusFilter = (statusStr != null && !statusStr.isEmpty() && !"ALL".equalsIgnoreCase(statusStr))
                ? TicketStatus.fromString(statusStr) : null;
        TicketSeverity severityFilter = (severityStr != null && !severityStr.isEmpty() && !"ALL".equalsIgnoreCase(severityStr))
                ? TicketSeverity.fromString(severityStr) : null;

        // 2. Data assembly
        List<DeviceHealthScore> healthScores = maintenanceService.getAllDeviceHealthScores();
        List<MaintenanceTicket> tickets = maintenanceService.getTickets(statusFilter, severityFilter);
        List<EnergyDevice> devices = deviceService.getAllDevices();
        long openTicketsCount = maintenanceService.getOpenTicketCount();

        req.setAttribute("healthScores", healthScores);
        req.setAttribute("tickets", tickets);
        req.setAttribute("devices", devices);
        req.setAttribute("openTicketsCount", openTicketsCount);
        req.setAttribute("selectedStatus", statusFilter != null ? statusFilter.name() : "ALL");
        req.setAttribute("selectedSeverity", severityFilter != null ? severityFilter.name() : "ALL");
        req.setAttribute("activeNav", "maintenance");

        req.getRequestDispatcher("/WEB-INF/views/admin/maintenance.jsp").forward(req, resp);
    }

    private void handleDeviceDetail(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idStr = req.getParameter("deviceId");
        try {
            Long deviceId = Long.parseLong(idStr);
            EnergyDevice device = deviceService.getDeviceById(deviceId);
            if (device != null) {
                Optional<DeviceHealthScore> scoreOpt = maintenanceService.getDeviceHealthScore(deviceId);
                List<MaintenanceTicket> deviceTickets = maintenanceService.getTicketsForDevice(deviceId);
                List<EnergyReading> recentReadings = energyService.getRecentReadings(deviceId, 10);

                req.setAttribute("device", device);
                req.setAttribute("healthScore", scoreOpt.orElse(null));
                req.setAttribute("deviceTickets", deviceTickets);
                req.setAttribute("recentReadings", recentReadings);
                req.setAttribute("activeNav", "maintenance");

                req.getRequestDispatcher("/WEB-INF/views/admin/device-detail.jsp").forward(req, resp);
                return;
            }
        } catch (Exception ex) {
            logger.warn("Invalid deviceId for detail view: {}", idStr);
        }

        resp.sendRedirect(req.getContextPath() + Constants.URL_ADMIN_MAINTENANCE);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        String action = req.getParameter("action");

        try {
            if ("createTicket".equalsIgnoreCase(action)) {
                handleCreateTicket(req, session);
            } else if ("updateStatus".equalsIgnoreCase(action)) {
                handleUpdateStatus(req, session);
            } else if ("updateTicket".equalsIgnoreCase(action)) {
                handleUpdateTicket(req, session);
            } else {
                session.setAttribute(Constants.FLASH_ERROR, "Unknown maintenance action requested.");
            }
        } catch (ValidationException ve) {
            session.setAttribute(Constants.FLASH_ERROR, ve.getMessage());
        } catch (Exception ex) {
            logger.error("Error executing maintenance action: action={}", action, ex);
            session.setAttribute(Constants.FLASH_ERROR, "Failed to process maintenance ticket request.");
        }

        String referer = req.getHeader("Referer");
        if (referer != null && !referer.isEmpty()) {
            resp.sendRedirect(referer);
        } else {
            resp.sendRedirect(req.getContextPath() + Constants.URL_ADMIN_MAINTENANCE);
        }
    }

    private void handleCreateTicket(HttpServletRequest req, HttpSession session) {
        Long deviceId = Long.parseLong(req.getParameter("deviceId"));
        String title = req.getParameter("title");
        String severityStr = req.getParameter("severity");
        String description = req.getParameter("description");
        String assignedTo = req.getParameter("assignedTo");

        TicketSeverity severity = TicketSeverity.fromString(severityStr);

        MaintenanceTicket ticket = maintenanceService.createTicket(deviceId, title, severity, description, assignedTo);
        session.setAttribute(Constants.FLASH_SUCCESS, "Maintenance Ticket " + ticket.getTicketCode() + " logged successfully.");
    }

    private void handleUpdateStatus(HttpServletRequest req, HttpSession session) {
        Long ticketId = Long.parseLong(req.getParameter("ticketId"));
        String statusStr = req.getParameter("status");
        TicketStatus status = TicketStatus.fromString(statusStr);

        maintenanceService.updateTicketStatus(ticketId, status);
        session.setAttribute(Constants.FLASH_SUCCESS, "Ticket status updated to " + status.getLabel() + ".");
    }

    private void handleUpdateTicket(HttpServletRequest req, HttpSession session) {
        Long ticketId = Long.parseLong(req.getParameter("ticketId"));
        String title = req.getParameter("title");
        String severityStr = req.getParameter("severity");
        String description = req.getParameter("description");
        String assignedTo = req.getParameter("assignedTo");
        String statusStr = req.getParameter("status");

        TicketSeverity severity = TicketSeverity.fromString(severityStr);
        TicketStatus status = TicketStatus.fromString(statusStr);

        maintenanceService.updateTicket(ticketId, title, severity, description, assignedTo, status);
        session.setAttribute(Constants.FLASH_SUCCESS, "Maintenance ticket updated successfully.");
    }
}
