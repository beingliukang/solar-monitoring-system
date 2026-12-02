package com.solar.dao.impl;

import com.solar.dao.EnergySummaryDao;
import com.solar.exception.DataAccessException;
import com.solar.model.EnergySummary;
import com.solar.util.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * JDBC implementation of EnergySummaryDao for daily sustainability and energy rollups.
 */
public class EnergySummaryDaoImpl implements EnergySummaryDao {
    private static final Logger logger = LoggerFactory.getLogger(EnergySummaryDaoImpl.class);
    private final DBConnection dbConnection;

    public EnergySummaryDaoImpl() {
        this.dbConnection = DBConnection.getInstance();
    }

    public EnergySummaryDaoImpl(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public boolean upsert(EnergySummary summary) {
        String sql = "INSERT INTO energy_summaries (owner_id, summary_date, solar_generated_kwh, grid_consumed_kwh, " +
                     "battery_charge_kwh, battery_discharge_kwh, estimated_cost, estimated_savings, " +
                     "self_consumption_pct, co2_avoided_kg, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE " +
                     "solar_generated_kwh = VALUES(solar_generated_kwh), " +
                     "grid_consumed_kwh = VALUES(grid_consumed_kwh), " +
                     "battery_charge_kwh = VALUES(battery_charge_kwh), " +
                     "battery_discharge_kwh = VALUES(battery_discharge_kwh), " +
                     "estimated_cost = VALUES(estimated_cost), " +
                     "estimated_savings = VALUES(estimated_savings), " +
                     "self_consumption_pct = VALUES(self_consumption_pct), " +
                     "co2_avoided_kg = VALUES(co2_avoided_kg)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, summary.getOwnerId());
            ps.setDate(2, java.sql.Date.valueOf(summary.getSummaryDate()));
            ps.setDouble(3, summary.getSolarGeneratedKwh());
            ps.setDouble(4, summary.getGridConsumedKwh());
            ps.setDouble(5, summary.getBatteryChargeKwh());
            ps.setDouble(6, summary.getBatteryDischargeKwh());
            ps.setDouble(7, summary.getEstimatedCost());
            ps.setDouble(8, summary.getEstimatedSavings());
            ps.setDouble(9, summary.getSelfConsumptionPct());
            ps.setDouble(10, summary.getCo2AvoidedKg());
            ps.setTimestamp(11, Timestamp.valueOf(summary.getCreatedAt() != null ? summary.getCreatedAt() : LocalDateTime.now()));

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) {
                        summary.setId(gk.getLong(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            logger.error("Error upserting energy summary for owner: {}, date: {}", summary.getOwnerId(), summary.getSummaryDate(), e);
            throw new DataAccessException("Failed to persist energy summary", e);
        }
    }

    @Override
    public Optional<EnergySummary> findByOwnerAndDate(Long ownerId, LocalDate date) {
        String sql = "SELECT id, owner_id, summary_date, solar_generated_kwh, grid_consumed_kwh, " +
                     "battery_charge_kwh, battery_discharge_kwh, estimated_cost, estimated_savings, " +
                     "self_consumption_pct, co2_avoided_kg, created_at " +
                     "FROM energy_summaries WHERE owner_id = ? AND summary_date = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, ownerId);
            ps.setDate(2, java.sql.Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding energy summary for owner: {}, date: {}", ownerId, date, e);
            throw new DataAccessException("Failed to query energy summary", e);
        }
        return Optional.empty();
    }

    @Override
    public List<EnergySummary> findByOwnerAndDateRange(Long ownerId, LocalDate startDate, LocalDate endDate) {
        List<EnergySummary> list = new ArrayList<>();
        String sql = "SELECT id, owner_id, summary_date, solar_generated_kwh, grid_consumed_kwh, " +
                     "battery_charge_kwh, battery_discharge_kwh, estimated_cost, estimated_savings, " +
                     "self_consumption_pct, co2_avoided_kg, created_at " +
                     "FROM energy_summaries " +
                     "WHERE owner_id = ? AND summary_date BETWEEN ? AND ? " +
                     "ORDER BY summary_date ASC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, ownerId);
            ps.setDate(2, java.sql.Date.valueOf(startDate));
            ps.setDate(3, java.sql.Date.valueOf(endDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding energy summaries for owner: {} between {} and {}", ownerId, startDate, endDate, e);
            throw new DataAccessException("Failed to query energy summaries range", e);
        }
        return list;
    }

    @Override
    public Map<String, Object> getTotalsByOwnerAndRange(Long ownerId, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> totals = new HashMap<>();
        String sql = "SELECT " +
                     "COALESCE(SUM(solar_generated_kwh), 0) AS total_solar, " +
                     "COALESCE(SUM(grid_consumed_kwh), 0) AS total_grid, " +
                     "COALESCE(SUM(estimated_cost), 0) AS total_cost, " +
                     "COALESCE(SUM(estimated_savings), 0) AS total_savings, " +
                     "COALESCE(AVG(self_consumption_pct), 0) AS avg_self_consumption, " +
                     "COALESCE(SUM(co2_avoided_kg), 0) AS total_co2, " +
                     "COUNT(*) AS record_count " +
                     "FROM energy_summaries " +
                     "WHERE owner_id = ? AND summary_date BETWEEN ? AND ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, ownerId);
            ps.setDate(2, java.sql.Date.valueOf(startDate));
            ps.setDate(3, java.sql.Date.valueOf(endDate));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    totals.put("totalSolarKwh", Math.round(rs.getDouble("total_solar") * 100.0) / 100.0);
                    totals.put("totalGridKwh", Math.round(rs.getDouble("total_grid") * 100.0) / 100.0);
                    totals.put("totalCost", Math.round(rs.getDouble("total_cost") * 100.0) / 100.0);
                    totals.put("totalSavings", Math.round(rs.getDouble("total_savings") * 100.0) / 100.0);
                    totals.put("avgSelfConsumption", Math.round(rs.getDouble("avg_self_consumption") * 10.0) / 10.0);
                    totals.put("totalCo2Kg", Math.round(rs.getDouble("total_co2") * 100.0) / 100.0);
                    totals.put("recordCount", rs.getInt("record_count"));
                }
            }
        } catch (SQLException e) {
            logger.error("Error calculating summary totals for owner: {} between {} and {}", ownerId, startDate, endDate, e);
            throw new DataAccessException("Failed to calculate energy summary totals", e);
        }
        return totals;
    }

    private EnergySummary mapResultSet(ResultSet rs) throws SQLException {
        java.sql.Date d = rs.getDate("summary_date");
        Timestamp created = rs.getTimestamp("created_at");

        return new EnergySummary(
                rs.getLong("id"),
                rs.getLong("owner_id"),
                d != null ? d.toLocalDate() : LocalDate.now(),
                rs.getDouble("solar_generated_kwh"),
                rs.getDouble("grid_consumed_kwh"),
                rs.getDouble("battery_charge_kwh"),
                rs.getDouble("battery_discharge_kwh"),
                rs.getDouble("estimated_cost"),
                rs.getDouble("estimated_savings"),
                rs.getDouble("self_consumption_pct"),
                rs.getDouble("co2_avoided_kg"),
                created != null ? created.toLocalDateTime() : LocalDateTime.now()
        );
    }
}
