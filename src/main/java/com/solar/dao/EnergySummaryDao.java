package com.solar.dao;

import com.solar.model.EnergySummary;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Data Access Object interface for Daily Aggregated Energy and Sustainability Summaries.
 */
public interface EnergySummaryDao {
    boolean upsert(EnergySummary summary);
    Optional<EnergySummary> findByOwnerAndDate(Long ownerId, LocalDate date);
    List<EnergySummary> findByOwnerAndDateRange(Long ownerId, LocalDate startDate, LocalDate endDate);
    Map<String, Object> getTotalsByOwnerAndRange(Long ownerId, LocalDate startDate, LocalDate endDate);
}
