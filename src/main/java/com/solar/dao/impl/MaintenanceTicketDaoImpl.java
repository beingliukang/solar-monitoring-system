package com.solar.dao.impl;

import com.solar.dao.MaintenanceTicketDao;
import com.solar.enums.TicketSeverity;
import com.solar.enums.TicketStatus;
import com.solar.exception.DataAccessException;
import com.solar.model.MaintenanceTicket;
import com.solar.util.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of MaintenanceTicketDao for hardware maintenance and issue tracking.
 */
public class MaintenanceTicketDaoImpl implements MaintenanceTicketDao {
    private static final Logger logger = LoggerFactory.getLogger(MaintenanceTicketDaoImpl.class);
    private final DBConnection dbConnection;

    public MaintenanceTicketDaoImpl() {
        this.dbConnection = DBConnection.getInstance();
    }

    public MaintenanceTicketDaoImpl(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public boolean create(MaintenanceTicket ticket) {
        String sql = "INSERT INTO maintenance_tickets (ticket_code, device_id, title, severity, description, " +
                     "assigned_to, status, created_at, updated_at, resolved_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ticket.getTicketCode());
            ps.setLong(2, ticket.getDeviceId());
            ps.setString(3, ticket.getTitle());
            ps.setString(4, ticket.getSeverity().name());
            ps.setString(5, ticket.getDescription());
            ps.setString(6, ticket.getAssignedTo());
            ps.setString(7, ticket.getStatus().name());
            ps.setTimestamp(8, Timestamp.valueOf(ticket.getCreatedAt() != null ? ticket.getCreatedAt() : LocalDateTime.now()));
            ps.setTimestamp(9, Timestamp.valueOf(ticket.getUpdatedAt() != null ? ticket.getUpdatedAt() : LocalDateTime.now()));
            if (ticket.getResolvedAt() != null) {
                ps.setTimestamp(10, Timestamp.valueOf(ticket.getResolvedAt()));
            } else {
                ps.setNull(10, Types.TIMESTAMP);
            }

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) {
                        ticket.setId(gk.getLong(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            logger.error("Error creating maintenance ticket: {}", ticket.getTicketCode(), e);
            throw new DataAccessException("Failed to persist maintenance ticket", e);
        }
    }

    @Override
    public Optional<MaintenanceTicket> findById(Long id) {
        String sql = "SELECT t.id, t.ticket_code, t.device_id, t.title, t.severity, t.description, " +
                     "t.assigned_to, t.status, t.created_at, t.updated_at, t.resolved_at, " +
                     "d.device_code, d.name AS device_name, d.location AS device_location " +
                     "FROM maintenance_tickets t " +
                     "JOIN devices d ON t.device_id = d.id " +
                     "WHERE t.id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding maintenance ticket by id: {}", id, e);
            throw new DataAccessException("Failed to query maintenance ticket", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<MaintenanceTicket> findByCode(String ticketCode) {
        String sql = "SELECT t.id, t.ticket_code, t.device_id, t.title, t.severity, t.description, " +
                     "t.assigned_to, t.status, t.created_at, t.updated_at, t.resolved_at, " +
                     "d.device_code, d.name AS device_name, d.location AS device_location " +
                     "FROM maintenance_tickets t " +
                     "JOIN devices d ON t.device_id = d.id " +
                     "WHERE t.ticket_code = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ticketCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding maintenance ticket by code: {}", ticketCode, e);
            throw new DataAccessException("Failed to query maintenance ticket by code", e);
        }
        return Optional.empty();
    }

    @Override
    public List<MaintenanceTicket> findAll(TicketStatus statusFilter, TicketSeverity severityFilter) {
        List<MaintenanceTicket> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT t.id, t.ticket_code, t.device_id, t.title, t.severity, t.description, " +
                "t.assigned_to, t.status, t.created_at, t.updated_at, t.resolved_at, " +
                "d.device_code, d.name AS device_name, d.location AS device_location " +
                "FROM maintenance_tickets t " +
                "JOIN devices d ON t.device_id = d.id " +
                "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();
        if (statusFilter != null) {
            sql.append("AND t.status = ? ");
            params.add(statusFilter.name());
        }
        if (severityFilter != null) {
            sql.append("AND t.severity = ? ");
            params.add(severityFilter.name());
        }

        sql.append("ORDER BY CASE t.status WHEN 'OPEN' THEN 1 WHEN 'IN_PROGRESS' THEN 2 WHEN 'RESOLVED' THEN 3 ELSE 4 END, ");
        sql.append("CASE t.severity WHEN 'CRITICAL' THEN 1 WHEN 'HIGH' THEN 2 WHEN 'MEDIUM' THEN 3 ELSE 4 END, ");
        sql.append("t.created_at DESC");

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving all maintenance tickets", e);
            throw new DataAccessException("Failed to query maintenance tickets", e);
        }
        return list;
    }

    @Override
    public List<MaintenanceTicket> findByDeviceId(Long deviceId) {
        List<MaintenanceTicket> list = new ArrayList<>();
        String sql = "SELECT t.id, t.ticket_code, t.device_id, t.title, t.severity, t.description, " +
                     "t.assigned_to, t.status, t.created_at, t.updated_at, t.resolved_at, " +
                     "d.device_code, d.name AS device_name, d.location AS device_location " +
                     "FROM maintenance_tickets t " +
                     "JOIN devices d ON t.device_id = d.id " +
                     "WHERE t.device_id = ? " +
                     "ORDER BY t.created_at DESC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, deviceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving tickets for device: {}", deviceId, e);
            throw new DataAccessException("Failed to query device maintenance tickets", e);
        }
        return list;
    }

    @Override
    public boolean update(MaintenanceTicket ticket) {
        String sql = "UPDATE maintenance_tickets SET title = ?, severity = ?, description = ?, " +
                     "assigned_to = ?, status = ?, updated_at = ?, resolved_at = ? WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ticket.getTitle());
            ps.setString(2, ticket.getSeverity().name());
            ps.setString(3, ticket.getDescription());
            ps.setString(4, ticket.getAssignedTo());
            ps.setString(5, ticket.getStatus().name());
            ps.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            if (ticket.getResolvedAt() != null) {
                ps.setTimestamp(7, Timestamp.valueOf(ticket.getResolvedAt()));
            } else if (ticket.getStatus() == TicketStatus.RESOLVED || ticket.getStatus() == TicketStatus.CLOSED) {
                ps.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
            } else {
                ps.setNull(7, Types.TIMESTAMP);
            }
            ps.setLong(8, ticket.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating maintenance ticket id: {}", ticket.getId(), e);
            throw new DataAccessException("Failed to update maintenance ticket", e);
        }
    }

    @Override
    public boolean updateStatus(Long id, TicketStatus status) {
        String sql = "UPDATE maintenance_tickets SET status = ?, updated_at = NOW(), " +
                     "resolved_at = CASE WHEN ? IN ('RESOLVED', 'CLOSED') THEN NOW() ELSE NULL END " +
                     "WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, status.name());
            ps.setLong(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating status for ticket id: {}", id, e);
            throw new DataAccessException("Failed to update maintenance ticket status", e);
        }
    }

    @Override
    public long countOpenTickets() {
        String sql = "SELECT COUNT(*) FROM maintenance_tickets WHERE status IN ('OPEN', 'IN_PROGRESS')";
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getLong(1);
        } catch (SQLException e) {
            logger.error("Error counting open maintenance tickets", e);
        }
        return 0;
    }

    @Override
    public long countOpenTicketsByDevice(Long deviceId) {
        String sql = "SELECT COUNT(*) FROM maintenance_tickets WHERE device_id = ? AND status IN ('OPEN', 'IN_PROGRESS')";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, deviceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong(1);
            }
        } catch (SQLException e) {
            logger.error("Error counting open tickets for device: {}", deviceId, e);
        }
        return 0;
    }

    private MaintenanceTicket mapResultSet(ResultSet rs) throws SQLException {
        Timestamp created = rs.getTimestamp("created_at");
        Timestamp updated = rs.getTimestamp("updated_at");
        Timestamp resolved = rs.getTimestamp("resolved_at");

        MaintenanceTicket t = new MaintenanceTicket(
                rs.getLong("id"),
                rs.getString("ticket_code"),
                rs.getLong("device_id"),
                rs.getString("title"),
                TicketSeverity.fromString(rs.getString("severity")),
                rs.getString("description"),
                rs.getString("assigned_to"),
                TicketStatus.fromString(rs.getString("status")),
                created != null ? created.toLocalDateTime() : LocalDateTime.now(),
                updated != null ? updated.toLocalDateTime() : LocalDateTime.now(),
                resolved != null ? resolved.toLocalDateTime() : null
        );

        t.setDeviceCode(rs.getString("device_code"));
        t.setDeviceName(rs.getString("device_name"));
        t.setDeviceLocation(rs.getString("device_location"));
        return t;
    }
}
