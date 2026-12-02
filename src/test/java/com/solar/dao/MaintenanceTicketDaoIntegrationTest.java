package com.solar.dao;

import com.solar.dao.impl.MaintenanceTicketDaoImpl;
import com.solar.enums.TicketSeverity;
import com.solar.enums.TicketStatus;
import com.solar.model.MaintenanceTicket;
import com.solar.util.DBConnection;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test verifying MaintenanceTicketDao against active JDBC connection.
 */
public class MaintenanceTicketDaoIntegrationTest {

    private static MaintenanceTicketDao ticketDao;

    @BeforeAll
    static void init() {
        ticketDao = new MaintenanceTicketDaoImpl(DBConnection.getInstance());
    }

    @Test
    @DisplayName("Should create, find by code, update status and track ticket counts")
    void testTicketLifecycle() {
        String code = "TCK-TEST-" + System.currentTimeMillis();
        // Uses device 1 (seed device DEV-SP-001)
        MaintenanceTicket ticket = new MaintenanceTicket(
                null,
                code,
                1L,
                "Integration Test Inverter Alarm",
                TicketSeverity.HIGH,
                "Detailed diagnostic testing verifying ticket creation and resolution status.",
                "Elena Rostova",
                TicketStatus.OPEN,
                LocalDateTime.now(),
                LocalDateTime.now(),
                null
        );

        // 1. Create
        boolean created = ticketDao.create(ticket);
        assertTrue(created, "Ticket should be inserted successfully");
        assertNotNull(ticket.getId(), "Ticket ID should be assigned by generator");

        // 2. Find by code
        Optional<MaintenanceTicket> byCode = ticketDao.findByCode(code);
        assertTrue(byCode.isPresent(), "Ticket should be retrievable by unique code");
        assertEquals("Integration Test Inverter Alarm", byCode.get().getTitle());
        assertEquals(TicketSeverity.HIGH, byCode.get().getSeverity());
        assertEquals(TicketStatus.OPEN, byCode.get().getStatus());

        // 3. Update Status to RESOLVED
        boolean statusUpdated = ticketDao.updateStatus(ticket.getId(), TicketStatus.RESOLVED);
        assertTrue(statusUpdated, "Status update should succeed");

        Optional<MaintenanceTicket> updatedOpt = ticketDao.findById(ticket.getId());
        assertTrue(updatedOpt.isPresent());
        assertEquals(TicketStatus.RESOLVED, updatedOpt.get().getStatus());
        assertNotNull(updatedOpt.get().getResolvedAt(), "Resolved timestamp should be populated");

        // 4. Query with filter
        List<MaintenanceTicket> resolvedTickets = ticketDao.findAll(TicketStatus.RESOLVED, null);
        assertNotNull(resolvedTickets);
        assertTrue(resolvedTickets.stream().anyMatch(t -> t.getTicketCode().equals(code)));
    }
}
