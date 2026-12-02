package com.solar.dao;

import com.solar.enums.RecommendationStatus;
import com.solar.model.Recommendation;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Smart Energy Planner Recommendations.
 */
public interface RecommendationDao {
    boolean create(Recommendation recommendation);
    Optional<Recommendation> findById(Long id);
    List<Recommendation> findByUserId(Long userId, int limit);
    List<Recommendation> findByUserIdAndStatus(Long userId, RecommendationStatus status);
    List<Recommendation> findActiveByUserId(Long userId);
    boolean updateStatus(Long id, Long userId, RecommendationStatus status);
    boolean hasActiveRuleRecommendation(Long userId, String ruleCode);
    boolean delete(Long id);
}
