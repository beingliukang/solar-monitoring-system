package com.solar.dao;

import com.solar.model.TariffPeriod;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Electricity Tariff Periods.
 */
public interface TariffDao {
    boolean create(TariffPeriod period);
    Optional<TariffPeriod> findById(Long id);
    List<TariffPeriod> findAll();
    List<TariffPeriod> findActiveTariffs();
    boolean update(TariffPeriod period);
    boolean toggleActive(Long id, boolean active);
    boolean delete(Long id);
}
