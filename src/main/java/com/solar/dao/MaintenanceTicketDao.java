package com.solar.dao;

import com.solar.enums.TicketSeverity;
import com.solar.enums.TicketStatus;
import com.solar.model.MaintenanceTicket;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Hardware Maintenance Tickets.
 */
public interface MaintenanceTicketDao {
    boolean create(MaintenanceTicket ticket);
    Optional<MaintenanceTicket> findById(Long id);
    Optional<MaintenanceTicket> findByCode(String ticketCode);
    List<MaintenanceTicket> findAll(TicketStatus statusFilter, TicketSeverity severityFilter);
    List<MaintenanceTicket> findByDeviceId(Long deviceId);
    boolean update(MaintenanceTicket ticket);
    boolean updateStatus(Long id, TicketStatus status);
    long countOpenTickets();
    long countOpenTicketsByDevice(Long deviceId);
}
