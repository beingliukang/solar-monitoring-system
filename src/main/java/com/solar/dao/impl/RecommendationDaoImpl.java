package com.solar.dao.impl;

import com.solar.dao.RecommendationDao;
import com.solar.enums.RecommendationPriority;
import com.solar.enums.RecommendationStatus;
import com.solar.exception.DataAccessException;
import com.solar.model.Recommendation;
import com.solar.util.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of RecommendationDao for Smart Energy Planner recommendations.
 */
public class RecommendationDaoImpl implements RecommendationDao {
    private static final Logger logger = LoggerFactory.getLogger(RecommendationDaoImpl.class);
    private final DBConnection dbConnection;

    public RecommendationDaoImpl() {
        this.dbConnection = DBConnection.getInstance();
    }

    public RecommendationDaoImpl(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public boolean create(Recommendation r) {
        String sql = "INSERT INTO recommendations (user_id, device_id, rule_code, title, reason, priority, " +
                     "category, estimated_savings, status, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, r.getUserId());
            if (r.getDeviceId() != null && r.getDeviceId() > 0) {
                ps.setLong(2, r.getDeviceId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }
            ps.setString(3, r.getRuleCode());
            ps.setString(4, r.getTitle());
            ps.setString(5, r.getReason());
            ps.setString(6, r.getPriority().name());
            ps.setString(7, r.getCategory());
            ps.setDouble(8, r.getEstimatedSavings() != null ? r.getEstimatedSavings() : 0.0);
            ps.setString(9, r.getStatus().name());
            ps.setTimestamp(10, Timestamp.valueOf(r.getCreatedAt() != null ? r.getCreatedAt() : LocalDateTime.now()));

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) {
                        r.setId(gk.getLong(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            logger.error("Error creating recommendation for user: {}, rule: {}", r.getUserId(), r.getRuleCode(), e);
            throw new DataAccessException("Failed to persist recommendation", e);
        }
    }

    @Override
    public Optional<Recommendation> findById(Long id) {
        String sql = "SELECT r.id, r.user_id, r.device_id, r.rule_code, r.title, r.reason, r.priority, " +
                     "r.category, r.estimated_savings, r.status, r.created_at, " +
                     "d.device_code, d.name AS device_name " +
                     "FROM recommendations r " +
                     "LEFT JOIN devices d ON r.device_id = d.id " +
                     "WHERE r.id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding recommendation by id: {}", id, e);
            throw new DataAccessException("Failed to query recommendation", e);
        }
        return Optional.empty();
    }

    @Override
    public List<Recommendation> findByUserId(Long userId, int limit) {
        List<Recommendation> list = new ArrayList<>();
        String sql = "SELECT r.id, r.user_id, r.device_id, r.rule_code, r.title, r.reason, r.priority, " +
                     "r.category, r.estimated_savings, r.status, r.created_at, " +
                     "d.device_code, d.name AS device_name " +
                     "FROM recommendations r " +
                     "LEFT JOIN devices d ON r.device_id = d.id " +
                     "WHERE r.user_id = ? " +
                     "ORDER BY CASE r.status WHEN 'NEW' THEN 1 WHEN 'VIEWED' THEN 2 ELSE 3 END, " +
                     "CASE r.priority WHEN 'HIGH' THEN 1 WHEN 'MEDIUM' THEN 2 ELSE 3 END, " +
                     "r.created_at DESC LIMIT ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error querying recommendations for user: {}", userId, e);
            throw new DataAccessException("Failed to query user recommendations", e);
        }
        return list;
    }

    @Override
    public List<Recommendation> findByUserIdAndStatus(Long userId, RecommendationStatus status) {
        List<Recommendation> list = new ArrayList<>();
        String sql = "SELECT r.id, r.user_id, r.device_id, r.rule_code, r.title, r.reason, r.priority, " +
                     "r.category, r.estimated_savings, r.status, r.created_at, " +
                     "d.device_code, d.name AS device_name " +
                     "FROM recommendations r " +
                     "LEFT JOIN devices d ON r.device_id = d.id " +
                     "WHERE r.user_id = ? AND r.status = ? " +
                     "ORDER BY CASE r.priority WHEN 'HIGH' THEN 1 WHEN 'MEDIUM' THEN 2 ELSE 3 END, " +
                     "r.created_at DESC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error querying recommendations by status for user: {}", userId, e);
            throw new DataAccessException("Failed to query recommendations by status", e);
        }
        return list;
    }

    @Override
    public List<Recommendation> findActiveByUserId(Long userId) {
        List<Recommendation> list = new ArrayList<>();
        String sql = "SELECT r.id, r.user_id, r.device_id, r.rule_code, r.title, r.reason, r.priority, " +
                     "r.category, r.estimated_savings, r.status, r.created_at, " +
                     "d.device_code, d.name AS device_name " +
                     "FROM recommendations r " +
                     "LEFT JOIN devices d ON r.device_id = d.id " +
                     "WHERE r.user_id = ? AND r.status IN ('NEW', 'VIEWED') " +
                     "ORDER BY CASE r.priority WHEN 'HIGH' THEN 1 WHEN 'MEDIUM' THEN 2 ELSE 3 END, " +
                     "r.created_at DESC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error querying active recommendations for user: {}", userId, e);
            throw new DataAccessException("Failed to query active recommendations", e);
        }
        return list;
    }

    @Override
    public boolean updateStatus(Long id, Long userId, RecommendationStatus status) {
        String sql = "UPDATE recommendations SET status = ? WHERE id = ? AND user_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setLong(2, id);
            ps.setLong(3, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating recommendation status for id: {}, user: {}", id, userId, e);
            throw new DataAccessException("Failed to update recommendation status", e);
        }
    }

    @Override
    public boolean hasActiveRuleRecommendation(Long userId, String ruleCode) {
        String sql = "SELECT 1 FROM recommendations WHERE user_id = ? AND rule_code = ? AND status IN ('NEW', 'VIEWED') LIMIT 1";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, ruleCode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            logger.error("Error checking active rule recommendation for user: {}, rule: {}", userId, ruleCode, e);
            return false;
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM recommendations WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error deleting recommendation id: {}", id, e);
            throw new DataAccessException("Failed to delete recommendation", e);
        }
    }

    private Recommendation mapResultSet(ResultSet rs) throws SQLException {
        Timestamp created = rs.getTimestamp("created_at");
        Long devId = rs.getObject("device_id") != null ? rs.getLong("device_id") : null;

        Recommendation r = new Recommendation(
                rs.getLong("id"),
                rs.getLong("user_id"),
                devId,
                rs.getString("rule_code"),
                rs.getString("title"),
                rs.getString("reason"),
                RecommendationPriority.fromString(rs.getString("priority")),
                rs.getString("category"),
                rs.getDouble("estimated_savings"),
                RecommendationStatus.fromString(rs.getString("status")),
                created != null ? created.toLocalDateTime() : LocalDateTime.now()
        );

        r.setDeviceCode(rs.getString("device_code"));
        r.setDeviceName(rs.getString("device_name"));
        return r;
    }
}
