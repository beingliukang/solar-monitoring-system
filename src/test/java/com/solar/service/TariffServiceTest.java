package com.solar.service;

import com.solar.dao.TariffDao;
import com.solar.enums.TariffCategory;
import com.solar.model.TariffPeriod;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for TariffService active period resolution and midnight interval logic.
 */
public class TariffServiceTest {

    private TariffService tariffService;
    private List<TariffPeriod> mockTariffs;

    @BeforeEach
    void setUp() {
        mockTariffs = new ArrayList<>();
        // 1. Overnight Off-Peak: 22:00 to 06:00 @ $0.10
        mockTariffs.add(new TariffPeriod(1L, "Night Off-Peak", LocalTime.of(22, 0), LocalTime.of(6, 0),
                0.1000, TariffCategory.OFF_PEAK, true, LocalDateTime.now()));
        // 2. Daytime Standard: 06:00 to 14:00 @ $0.18
        mockTariffs.add(new TariffPeriod(2L, "Daytime Standard", LocalTime.of(6, 0), LocalTime.of(14, 0),
                0.1800, TariffCategory.STANDARD, true, LocalDateTime.now()));
        // 3. Afternoon Peak: 14:00 to 20:00 @ $0.32
        mockTariffs.add(new TariffPeriod(3L, "Afternoon Peak", LocalTime.of(14, 0), LocalTime.of(20, 0),
                0.3200, TariffCategory.PEAK, true, LocalDateTime.now()));
        // 4. Evening Standard: 20:00 to 22:00 @ $0.18
        mockTariffs.add(new TariffPeriod(4L, "Evening Standard", LocalTime.of(20, 0), LocalTime.of(22, 0),
                0.1800, TariffCategory.STANDARD, true, LocalDateTime.now()));

        TariffDao mockDao = new TariffDao() {
            @Override public boolean create(TariffPeriod p) { mockTariffs.add(p); return true; }
            @Override public Optional<TariffPeriod> findById(Long id) { return mockTariffs.stream().filter(t -> t.getId().equals(id)).findFirst(); }
            @Override public List<TariffPeriod> findAll() { return mockTariffs; }
            @Override public List<TariffPeriod> findActiveTariffs() { return mockTariffs.stream().filter(TariffPeriod::isActive).toList(); }
            @Override public boolean update(TariffPeriod p) { return true; }
            @Override public boolean toggleActive(Long id, boolean active) { return true; }
            @Override public boolean delete(Long id) { return mockTariffs.removeIf(t -> t.getId().equals(id)); }
        };

        this.tariffService = new TariffService(mockDao);
    }

    @Test
    @DisplayName("Should correctly resolve daytime standard tariff")
    void testStandardDaytimeTariff() {
        TariffPeriod tp = tariffService.getActiveTariffAt(LocalTime.of(10, 30));
        assertNotNull(tp);
        assertEquals("Daytime Standard", tp.getName());
        assertEquals(TariffCategory.STANDARD, tp.getCategory());
        assertEquals(0.1800, tp.getRatePerKwh(), 0.0001);
    }

    @Test
    @DisplayName("Should correctly resolve afternoon peak demand tariff")
    void testAfternoonPeakTariff() {
        TariffPeriod tp = tariffService.getActiveTariffAt(LocalTime.of(16, 45));
        assertNotNull(tp);
        assertEquals("Afternoon Peak", tp.getName());
        assertEquals(TariffCategory.PEAK, tp.getCategory());
        assertEquals(0.3200, tp.getRatePerKwh(), 0.0001);
    }

    @Test
    @DisplayName("Should correctly handle overnight intervals wrapping across midnight")
    void testOvernightIntervalAcrossMidnight() {
        // 23:30 (before midnight) -> Off-Peak
        TariffPeriod lateNight = tariffService.getActiveTariffAt(LocalTime.of(23, 30));
        assertNotNull(lateNight);
        assertEquals("Night Off-Peak", lateNight.getName());
        assertEquals(TariffCategory.OFF_PEAK, lateNight.getCategory());

        // 03:15 (after midnight) -> Off-Peak
        TariffPeriod earlyMorning = tariffService.getActiveTariffAt(LocalTime.of(3, 15));
        assertNotNull(earlyMorning);
        assertEquals("Night Off-Peak", earlyMorning.getName());
        assertEquals(TariffCategory.OFF_PEAK, earlyMorning.getCategory());
    }

    @Test
    @DisplayName("Should return default fallback rate if all tariffs are disabled")
    void testDefaultFallbackTariff() {
        for (TariffPeriod tp : mockTariffs) {
            tp.setActive(false);
        }
        TariffPeriod fallback = tariffService.getActiveTariffAt(LocalTime.of(12, 0));
        assertNotNull(fallback);
        assertEquals(0.1800, fallback.getRatePerKwh(), 0.0001);
        assertEquals(TariffCategory.STANDARD, fallback.getCategory());
    }
}
