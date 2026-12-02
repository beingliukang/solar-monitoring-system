package com.solar.service;

import com.solar.dao.TariffDao;
import com.solar.dao.impl.TariffDaoImpl;
import com.solar.enums.TariffCategory;
import com.solar.exception.ValidationException;
import com.solar.model.TariffPeriod;
import com.solar.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Business service managing Time-of-Use electricity tariffs and active rate resolutions.
 */
public class TariffService {
    private static final Logger logger = LoggerFactory.getLogger(TariffService.class);
    private final TariffDao tariffDao;

    public TariffService() {
        this.tariffDao = new TariffDaoImpl();
    }

    public TariffService(TariffDao tariffDao) {
        this.tariffDao = tariffDao;
    }

    public List<TariffPeriod> getAllTariffs() {
        return tariffDao.findAll();
    }

    public List<TariffPeriod> getActiveTariffs() {
        return tariffDao.findActiveTariffs();
    }

    public Optional<TariffPeriod> getTariffById(Long id) {
        return tariffDao.findById(id);
    }

    /**
     * Resolves the tariff period currently in effect based on system time.
     * If no customized period matches, returns a default fallback tariff.
     */
    public TariffPeriod getCurrentActiveTariff() {
        return getActiveTariffAt(LocalTime.now());
    }

    /**
     * Resolves the active tariff period for a specific time of day.
     */
    public TariffPeriod getActiveTariffAt(LocalTime time) {
        List<TariffPeriod> activeTariffs = tariffDao.findActiveTariffs();
        for (TariffPeriod tp : activeTariffs) {
            if (tp.coversTime(time)) {
                return tp;
            }
        }

        // Standard fallback if no custom period covers this time slot
        return new TariffPeriod(
                0L,
                "Standard Default Grid Rate",
                LocalTime.of(0, 0),
                LocalTime.of(23, 59),
                0.1800,
                TariffCategory.STANDARD,
                true,
                LocalDateTime.now()
        );
    }

    /**
     * Checks if a Peak Demand tariff period is approaching within the given window of minutes.
     */
    public boolean isPeakTariffApproaching(int withinMinutes) {
        LocalTime targetTime = LocalTime.now().plusMinutes(withinMinutes);
        TariffPeriod nextTariff = getActiveTariffAt(targetTime);
        TariffPeriod currentTariff = getCurrentActiveTariff();

        return nextTariff.getCategory() == TariffCategory.PEAK &&
               (currentTariff.getCategory() != TariffCategory.PEAK || nextTariff.getRatePerKwh() > currentTariff.getRatePerKwh());
    }

    public TariffPeriod createTariff(String name, LocalTime startTime, LocalTime endTime,
                                     Double ratePerKwh, TariffCategory category, boolean active) {
        ValidationUtil.requireNonBlank(name, "Tariff Name");
        if (startTime == null || endTime == null) {
            throw new ValidationException("Start and End times are required.");
        }
        if (startTime.equals(endTime)) {
            throw new ValidationException("Start time and end time cannot be identical.");
        }
        ValidationUtil.validateTariffRate(ratePerKwh);

        TariffPeriod tp = new TariffPeriod(null, name.trim(), startTime, endTime, ratePerKwh,
                category != null ? category : TariffCategory.STANDARD, active, LocalDateTime.now());

        tariffDao.create(tp);
        logger.info("Created new tariff period: {} ({} - {}, ${}/kWh)", name, startTime, endTime, ratePerKwh);
        return tp;
    }

    public boolean updateTariff(Long id, String name, LocalTime startTime, LocalTime endTime,
                                Double ratePerKwh, TariffCategory category, boolean active) {
        ValidationUtil.requireNonBlank(name, "Tariff Name");
        if (startTime == null || endTime == null) {
            throw new ValidationException("Start and End times are required.");
        }
        if (startTime.equals(endTime)) {
            throw new ValidationException("Start time and end time cannot be identical.");
        }
        ValidationUtil.validateTariffRate(ratePerKwh);

        TariffPeriod tp = new TariffPeriod(id, name.trim(), startTime, endTime, ratePerKwh,
                category != null ? category : TariffCategory.STANDARD, active, LocalDateTime.now());

        return tariffDao.update(tp);
    }

    public boolean toggleActive(Long id, boolean active) {
        return tariffDao.toggleActive(id, active);
    }

    public boolean deleteTariff(Long id) {
        return tariffDao.delete(id);
    }
}
