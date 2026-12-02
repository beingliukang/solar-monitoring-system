package com.solar.dao.impl;

import com.solar.dao.TariffDao;
import com.solar.enums.TariffCategory;
import com.solar.exception.DataAccessException;
import com.solar.model.TariffPeriod;
import com.solar.util.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of TariffDao for Time-of-Use pricing management.
 */
public class TariffDaoImpl implements TariffDao {
    private static final Logger logger = LoggerFactory.getLogger(TariffDaoImpl.class);
    private final DBConnection dbConnection;

    public TariffDaoImpl() {
        this.dbConnection = DBConnection.getInstance();
    }

    public TariffDaoImpl(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public boolean create(TariffPeriod period) {
        String sql = "INSERT INTO tariff_periods (name, start_time, end_time, rate_per_kwh, category, is_active, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, period.getName());
            ps.setTime(2, Time.valueOf(period.getStartTime()));
            ps.setTime(3, Time.valueOf(period.getEndTime()));
            ps.setDouble(4, period.getRatePerKwh());
            ps.setString(5, period.getCategory().name());
            ps.setBoolean(6, period.isActive());
            ps.setTimestamp(7, Timestamp.valueOf(period.getCreatedAt() != null ? period.getCreatedAt() : LocalDateTime.now()));

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) {
                        period.setId(gk.getLong(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            logger.error("Error creating tariff period: {}", period.getName(), e);
            throw new DataAccessException("Failed to persist tariff period", e);
        }
    }

    @Override
    public Optional<TariffPeriod> findById(Long id) {
        String sql = "SELECT id, name, start_time, end_time, rate_per_kwh, category, is_active, created_at " +
                     "FROM tariff_periods WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding tariff period by id: {}", id, e);
            throw new DataAccessException("Failed to query tariff period", e);
        }
        return Optional.empty();
    }

    @Override
    public List<TariffPeriod> findAll() {
        List<TariffPeriod> list = new ArrayList<>();
        String sql = "SELECT id, name, start_time, end_time, rate_per_kwh, category, is_active, created_at " +
                     "FROM tariff_periods ORDER BY start_time ASC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving all tariff periods", e);
            throw new DataAccessException("Failed to query tariff periods", e);
        }
        return list;
    }

    @Override
    public List<TariffPeriod> findActiveTariffs() {
        List<TariffPeriod> list = new ArrayList<>();
        String sql = "SELECT id, name, start_time, end_time, rate_per_kwh, category, is_active, created_at " +
                     "FROM tariff_periods WHERE is_active = TRUE ORDER BY start_time ASC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving active tariff periods", e);
            throw new DataAccessException("Failed to query active tariff periods", e);
        }
        return list;
    }

    @Override
    public boolean update(TariffPeriod period) {
        String sql = "UPDATE tariff_periods SET name = ?, start_time = ?, end_time = ?, rate_per_kwh = ?, " +
                     "category = ?, is_active = ? WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, period.getName());
            ps.setTime(2, Time.valueOf(period.getStartTime()));
            ps.setTime(3, Time.valueOf(period.getEndTime()));
            ps.setDouble(4, period.getRatePerKwh());
            ps.setString(5, period.getCategory().name());
            ps.setBoolean(6, period.isActive());
            ps.setLong(7, period.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating tariff period id: {}", period.getId(), e);
            throw new DataAccessException("Failed to update tariff period", e);
        }
    }

    @Override
    public boolean toggleActive(Long id, boolean active) {
        String sql = "UPDATE tariff_periods SET is_active = ? WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error toggling tariff active state for id: {}", id, e);
            throw new DataAccessException("Failed to toggle tariff status", e);
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM tariff_periods WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error deleting tariff period id: {}", id, e);
            throw new DataAccessException("Failed to delete tariff period", e);
        }
    }

    private TariffPeriod mapResultSet(ResultSet rs) throws SQLException {
        Time start = rs.getTime("start_time");
        Time end = rs.getTime("end_time");
        Timestamp created = rs.getTimestamp("created_at");

        return new TariffPeriod(
                rs.getLong("id"),
                rs.getString("name"),
                start != null ? start.toLocalTime() : LocalTime.of(0, 0),
                end != null ? end.toLocalTime() : LocalTime.of(23, 59),
                rs.getDouble("rate_per_kwh"),
                TariffCategory.fromString(rs.getString("category")),
                rs.getBoolean("is_active"),
                created != null ? created.toLocalDateTime() : LocalDateTime.now()
        );
    }
}
