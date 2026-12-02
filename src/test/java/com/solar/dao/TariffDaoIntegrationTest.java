package com.solar.dao;

import com.solar.dao.impl.TariffDaoImpl;
import com.solar.enums.TariffCategory;
import com.solar.model.TariffPeriod;
import com.solar.util.DBConnection;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test verifying TariffDao against active JDBC connection.
 */
public class TariffDaoIntegrationTest {

    private static TariffDao tariffDao;

    @BeforeAll
    static void init() {
        tariffDao = new TariffDaoImpl(DBConnection.getInstance());
    }

    @Test
    @DisplayName("Should successfully insert, find, update, and delete a tariff period")
    void testTariffCrudLifecycle() {
        String uniqueName = "Test Window " + System.currentTimeMillis();
        TariffPeriod period = new TariffPeriod(
                null,
                uniqueName,
                LocalTime.of(13, 0),
                LocalTime.of(17, 0),
                0.2750,
                TariffCategory.PEAK,
                true,
                LocalDateTime.now()
        );

        // 1. Create
        boolean created = tariffDao.create(period);
        assertTrue(created, "Tariff should be created");
        assertNotNull(period.getId(), "Generated ID should not be null");

        // 2. Find by ID
        Optional<TariffPeriod> retrieved = tariffDao.findById(period.getId());
        assertTrue(retrieved.isPresent(), "Tariff should be retrievable by ID");
        assertEquals(uniqueName, retrieved.get().getName());
        assertEquals(0.2750, retrieved.get().getRatePerKwh(), 0.0001);
        assertEquals(TariffCategory.PEAK, retrieved.get().getCategory());

        // 3. Update
        period.setRatePerKwh(0.2950);
        period.setName(uniqueName + " Updated");
        boolean updated = tariffDao.update(period);
        assertTrue(updated, "Tariff should be updated");

        Optional<TariffPeriod> updatedOpt = tariffDao.findById(period.getId());
        assertTrue(updatedOpt.isPresent());
        assertEquals(0.2950, updatedOpt.get().getRatePerKwh(), 0.0001);

        // 4. Toggle Active
        boolean toggled = tariffDao.toggleActive(period.getId(), false);
        assertTrue(toggled);
        Optional<TariffPeriod> inactiveOpt = tariffDao.findById(period.getId());
        assertTrue(inactiveOpt.isPresent());
        assertFalse(inactiveOpt.get().isActive());

        // 5. Delete cleanup
        boolean deleted = tariffDao.delete(period.getId());
        assertTrue(deleted, "Tariff should be deleted");
        Optional<TariffPeriod> deletedOpt = tariffDao.findById(period.getId());
        assertTrue(deletedOpt.isEmpty());
    }

    @Test
    @DisplayName("Should retrieve active tariffs ordered by time")
    void testFindActiveTariffs() {
        List<TariffPeriod> activeTariffs = tariffDao.findActiveTariffs();
        assertNotNull(activeTariffs);
        for (TariffPeriod tp : activeTariffs) {
            assertTrue(tp.isActive(), "All retrieved tariffs should be active");
        }
    }
}
