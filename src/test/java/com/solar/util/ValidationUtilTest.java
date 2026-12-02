package com.solar.util;

import com.solar.exception.ValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ValidationUtil input validators.
 */
public class ValidationUtilTest {

    @Test
    @DisplayName("Should accept valid email formats")
    void testValidEmails() {
        assertDoesNotThrow(() -> ValidationUtil.validateEmail("alice@solar.local"));
        assertDoesNotThrow(() -> ValidationUtil.validateEmail("admin.test+solar@domain.co.uk"));
    }

    @Test
    @DisplayName("Should reject malformed email formats")
    void testInvalidEmails() {
        assertThrows(ValidationException.class, () -> ValidationUtil.validateEmail("invalid-email"));
        assertThrows(ValidationException.class, () -> ValidationUtil.validateEmail("test@.com"));
        assertThrows(ValidationException.class, () -> ValidationUtil.validateEmail(null));
    }

    @Test
    @DisplayName("Should enforce minimum password length of 6 characters")
    void testPasswordValidation() {
        assertDoesNotThrow(() -> ValidationUtil.validatePassword("secret123"));
        assertThrows(ValidationException.class, () -> ValidationUtil.validatePassword("12345"));
        assertThrows(ValidationException.class, () -> ValidationUtil.validatePassword(null));
    }

    @Test
    @DisplayName("Should validate tariff rates within reasonable bounds")
    void testTariffRateValidation() {
        assertDoesNotThrow(() -> ValidationUtil.validateTariffRate(0.18));
        assertDoesNotThrow(() -> ValidationUtil.validateTariffRate(0.0001));
        assertDoesNotThrow(() -> ValidationUtil.validateTariffRate(4.99));

        assertThrows(ValidationException.class, () -> ValidationUtil.validateTariffRate(0.0));
        assertThrows(ValidationException.class, () -> ValidationUtil.validateTariffRate(-0.15));
        assertThrows(ValidationException.class, () -> ValidationUtil.validateTariffRate(5.50));
        assertThrows(ValidationException.class, () -> ValidationUtil.validateTariffRate(null));
    }

    @Test
    @DisplayName("Should validate maintenance ticket fields")
    void testMaintenanceTicketValidation() {
        assertDoesNotThrow(() -> ValidationUtil.validateMaintenanceTicket(
                "Inverter thermal derating",
                "Operating temperature exceeded 55 degrees Celsius.",
                "Marcus Vance"
        ));

        // Short title
        assertThrows(ValidationException.class, () -> ValidationUtil.validateMaintenanceTicket(
                "Fail",
                "Operating temperature exceeded 55 degrees Celsius.",
                "Marcus Vance"
        ));

        // Short description
        assertThrows(ValidationException.class, () -> ValidationUtil.validateMaintenanceTicket(
                "Valid Title Here",
                "Short",
                "Marcus Vance"
        ));

        // Blank assigned tech
        assertThrows(ValidationException.class, () -> ValidationUtil.validateMaintenanceTicket(
                "Valid Title Here",
                "Operating temperature exceeded 55 degrees Celsius.",
                "   "
        ));
    }
}
