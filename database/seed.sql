-- ============================================================================
-- Solar Energy Monitoring System
-- Database Seed Data (Sample Dataset for Testing & Evaluation)
-- Default Passwords:
-- Admin:      admin@solar.local   / admin123
-- Homeowners: alice@solar.local   / user123
--             bob@solar.local     / user123
--             charlie@solar.local / user123
-- ============================================================================

USE solar_db;

-- 1. Insert Initial System Settings
INSERT INTO system_settings (setting_key, setting_value, updated_at) VALUES
('system_name', 'Escanor Intelligent Solar Monitor', NOW()),
('tariff_per_kwh', '0.18', NOW()),
('low_battery_threshold', '20.0', NOW()),
('low_production_threshold', '30.0', NOW()),
('high_consumption_threshold', '7.5', NOW()),
('refresh_interval_sec', '5', NOW())
ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value);

-- 2. Insert Users (BCrypt hashes for 'admin123' and 'user123')
-- admin123: $2a$12$Nq9v7e8PqXbA7ZkZl8W5leF5mK2r1.L0d6Z8q5X.a8U7wK3r5pGeq
-- user123:  $2a$12$R.7w5b9Pz8a1K3l2W0v8XeF9mK5r3.L2d8Z0q7X.c0U9wK5r7pHeu
INSERT INTO users (id, name, email, password_hash, role, created_at, active) VALUES
(1, 'Administrator', 'admin@solar.local', '$2a$12$Nq9v7e8PqXbA7ZkZl8W5leF5mK2r1.L0d6Z8q5X.a8U7wK3r5pGeq', 'ADMIN', NOW(), TRUE),
(2, 'Alice Walker', 'alice@solar.local', '$2a$12$R.7w5b9Pz8a1K3l2W0v8XeF9mK5r3.L2d8Z0q7X.c0U9wK5r7pHeu', 'HOMEOWNER', NOW(), TRUE),
(3, 'Bob Jenkins', 'bob@solar.local', '$2a$12$R.7w5b9Pz8a1K3l2W0v8XeF9mK5r3.L2d8Z0q7X.c0U9wK5r7pHeu', 'HOMEOWNER', NOW(), TRUE),
(4, 'Charlie Davis', 'charlie@solar.local', '$2a$12$R.7w5b9Pz8a1K3l2W0v8XeF9mK5r3.L2d8Z0q7X.c0U9wK5r7pHeu', 'HOMEOWNER', NOW(), TRUE)
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 3. Insert 10 Devices
INSERT INTO devices (id, device_code, name, type, location, status, capacity_kw, owner_id, installed_on) VALUES
(1, 'DEV-SP-001', 'Rooftop Solar Array A', 'SOLAR_PANEL', 'Main Villa Roof, South Wing', 'ONLINE', 6.50, 2, '2023-03-15'),
(2, 'DEV-BAT-001', 'PowerVault Lithium L1', 'BATTERY', 'Garage Energy Center', 'ONLINE', 13.50, 2, '2023-03-16'),
(3, 'DEV-INV-001', 'SunnyBoy Hybrid 6.0', 'INVERTER', 'Garage Energy Center', 'ONLINE', 6.00, 2, '2023-03-16'),
(4, 'DEV-SM-001', 'SmartGrid Bi-Directional', 'SMART_METER', 'Utility Ingress Panel', 'ONLINE', 10.00, 2, '2023-03-15'),
(5, 'DEV-SP-002', 'Pergola High-Yield Solar', 'SOLAR_PANEL', 'Garden Terrace Canopy', 'ONLINE', 4.80, 3, '2023-06-10'),
(6, 'DEV-BAT-002', 'EcoPack LFP 10k', 'BATTERY', 'Basement Storage Vault', 'ONLINE', 10.00, 3, '2023-06-11'),
(7, 'DEV-INV-002', 'SolarEdge HD-Wave 5kW', 'INVERTER', 'Basement Utility Room', 'MAINTENANCE', 5.00, 3, '2023-06-11'),
(8, 'DEV-SM-002', 'Sub-panel Smart Monitor', 'SMART_METER', 'Primary Breaker Box', 'ONLINE', 8.00, 3, '2023-06-10'),
(9, 'DEV-SP-003', 'Bifacial Solar Carport', 'SOLAR_PANEL', 'West Driveway Carport', 'ONLINE', 5.20, 4, '2023-09-01'),
(10, 'DEV-SP-004', 'Auxiliary SunTracker Array', 'SOLAR_PANEL', 'East Lawn Ground Mount', 'OFFLINE', 3.50, 4, '2023-09-02')
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 4. Insert Storage Status for Battery Units
INSERT INTO storage_status (device_id, charge_percent, state, health_percent, updated_at) VALUES
(2, 78.50, 'CHARGING', 98.20, NOW()),
(6, 42.00, 'DISCHARGING', 95.80, NOW())
ON DUPLICATE KEY UPDATE charge_percent = VALUES(charge_percent), state = VALUES(state);

-- 5. Insert Sample Alerts
INSERT INTO alerts (user_id, device_id, severity, message, is_read, created_at) VALUES
(2, 2, 'INFO', 'PowerVault battery reached optimal float charge level.', TRUE, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(2, 1, 'WARNING', 'Solar production dropped 35% compared to expected peak irradiance.', FALSE, DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(3, 7, 'WARNING', 'Inverter scheduled maintenance cycle initiated.', FALSE, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(3, 6, 'CRITICAL', 'EcoPack battery temperature exceeded 42°C threshold.', FALSE, DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(4, 10, 'CRITICAL', 'Auxiliary SunTracker Array connection timed out (Device Offline).', FALSE, DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(1, 10, 'CRITICAL', 'System-wide event: Device DEV-SP-004 reported OFFLINE status.', FALSE, DATE_SUB(NOW(), INTERVAL 5 HOUR));

-- 6. Insert Historical 7-Day Energy Readings for Devices
-- Alice's Solar Panel (DEV-SP-001 / id=1)
INSERT INTO energy_readings (device_id, reading_time, production_kw, consumption_kw, battery_percent)
SELECT 1, DATE_SUB(NOW(), INTERVAL 6 DAY), 4.850, 1.200, 65.00 UNION ALL
SELECT 1, DATE_SUB(NOW(), INTERVAL 5 DAY), 5.200, 1.450, 72.00 UNION ALL
SELECT 1, DATE_SUB(NOW(), INTERVAL 4 DAY), 3.900, 1.800, 58.00 UNION ALL
SELECT 1, DATE_SUB(NOW(), INTERVAL 3 DAY), 5.800, 2.100, 80.00 UNION ALL
SELECT 1, DATE_SUB(NOW(), INTERVAL 2 DAY), 6.100, 1.600, 85.00 UNION ALL
SELECT 1, DATE_SUB(NOW(), INTERVAL 1 DAY), 5.400, 1.950, 75.00 UNION ALL
SELECT 1, DATE_SUB(NOW(), INTERVAL 12 HOUR), 4.200, 2.400, 70.00 UNION ALL
SELECT 1, DATE_SUB(NOW(), INTERVAL 6 HOUR), 5.750, 2.100, 78.00 UNION ALL
SELECT 1, DATE_SUB(NOW(), INTERVAL 2 HOUR), 4.900, 1.850, 79.50 UNION ALL
SELECT 1, NOW(), 4.650, 1.900, 78.50;

-- Alice's Battery (DEV-BAT-001 / id=2)
INSERT INTO energy_readings (device_id, reading_time, production_kw, consumption_kw, battery_percent)
SELECT 2, DATE_SUB(NOW(), INTERVAL 6 DAY), 0.000, 0.400, 65.00 UNION ALL
SELECT 2, DATE_SUB(NOW(), INTERVAL 5 DAY), 0.000, 0.500, 72.00 UNION ALL
SELECT 2, DATE_SUB(NOW(), INTERVAL 4 DAY), 0.000, 0.450, 58.00 UNION ALL
SELECT 2, DATE_SUB(NOW(), INTERVAL 3 DAY), 0.000, 0.380, 80.00 UNION ALL
SELECT 2, DATE_SUB(NOW(), INTERVAL 2 DAY), 0.000, 0.420, 85.00 UNION ALL
SELECT 2, DATE_SUB(NOW(), INTERVAL 1 DAY), 0.000, 0.400, 75.00 UNION ALL
SELECT 2, DATE_SUB(NOW(), INTERVAL 2 HOUR), 0.000, 0.350, 78.00 UNION ALL
SELECT 2, NOW(), 0.000, 0.320, 78.50;

-- Bob's Solar Panel (DEV-SP-002 / id=5)
INSERT INTO energy_readings (device_id, reading_time, production_kw, consumption_kw, battery_percent)
SELECT 5, DATE_SUB(NOW(), INTERVAL 6 DAY), 3.900, 2.100, 50.00 UNION ALL
SELECT 5, DATE_SUB(NOW(), INTERVAL 5 DAY), 4.100, 2.300, 55.00 UNION ALL
SELECT 5, DATE_SUB(NOW(), INTERVAL 4 DAY), 2.800, 2.600, 40.00 UNION ALL
SELECT 5, DATE_SUB(NOW(), INTERVAL 3 DAY), 4.400, 1.900, 60.00 UNION ALL
SELECT 5, DATE_SUB(NOW(), INTERVAL 2 DAY), 4.600, 2.200, 62.00 UNION ALL
SELECT 5, DATE_SUB(NOW(), INTERVAL 1 DAY), 3.950, 2.450, 48.00 UNION ALL
SELECT 5, NOW(), 3.800, 2.300, 42.00;

-- Charlie's Solar Panel (DEV-SP-003 / id=9)
INSERT INTO energy_readings (device_id, reading_time, production_kw, consumption_kw, battery_percent)
SELECT 9, DATE_SUB(NOW(), INTERVAL 6 DAY), 4.100, 1.500, 60.00 UNION ALL
SELECT 9, DATE_SUB(NOW(), INTERVAL 5 DAY), 4.300, 1.600, 65.00 UNION ALL
SELECT 9, DATE_SUB(NOW(), INTERVAL 4 DAY), 3.200, 1.900, 52.00 UNION ALL
SELECT 9, DATE_SUB(NOW(), INTERVAL 3 DAY), 4.700, 1.400, 70.00 UNION ALL
SELECT 9, DATE_SUB(NOW(), INTERVAL 2 DAY), 4.900, 1.700, 73.00 UNION ALL
SELECT 9, DATE_SUB(NOW(), INTERVAL 1 DAY), 4.250, 1.800, 68.00 UNION ALL
SELECT 9, NOW(), 4.150, 1.650, 66.00;

-- 7. Insert Initial Tariff Periods (Time-of-Use Schedule)
INSERT INTO tariff_periods (id, name, start_time, end_time, rate_per_kwh, category, is_active) VALUES
(1, 'Night Off-Peak', '22:00:00', '06:00:00', 0.1000, 'OFF_PEAK', TRUE),
(2, 'Morning Standard', '06:00:00', '14:00:00', 0.1800, 'STANDARD', TRUE),
(3, 'Afternoon Peak Demand', '14:00:00', '20:00:00', 0.3200, 'PEAK', TRUE),
(4, 'Evening Standard', '20:00:00', '22:00:00', 0.1800, 'STANDARD', TRUE)
ON DUPLICATE KEY UPDATE name = VALUES(name), rate_per_kwh = VALUES(rate_per_kwh);

-- 8. Insert 30-Day Historical Energy Summaries (Alice: owner_id = 2)
INSERT INTO energy_summaries (owner_id, summary_date, solar_generated_kwh, grid_consumed_kwh, battery_charge_kwh, battery_discharge_kwh, estimated_cost, estimated_savings, self_consumption_pct, co2_avoided_kg) VALUES
(2, DATE_SUB(CURRENT_DATE, INTERVAL 29 DAY), 28.50, 6.20, 11.20, 9.80, 1.36, 5.25, 78.20, 10.97),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 28 DAY), 31.20, 4.80, 12.50, 10.40, 1.05, 5.80, 84.60, 12.01),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 27 DAY), 26.40, 8.10, 10.10, 8.90, 1.78, 4.85, 69.30, 10.16),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 26 DAY), 33.80, 3.50, 13.00, 11.20, 0.77, 6.30, 89.60, 13.01),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 25 DAY), 30.10, 5.20, 11.80, 10.10, 1.14, 5.60, 82.70, 11.59),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 24 DAY), 22.40, 10.50, 8.50, 7.80, 2.31, 3.90, 53.10, 8.62),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 23 DAY), 25.60, 8.40, 9.60, 8.50, 1.85, 4.60, 67.20, 9.86),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 22 DAY), 32.40, 4.10, 12.80, 11.00, 0.90, 6.10, 87.30, 12.47),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 21 DAY), 29.80, 5.90, 11.40, 10.20, 1.30, 5.45, 80.20, 11.47),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 20 DAY), 27.30, 7.20, 10.50, 9.10, 1.58, 4.95, 73.60, 10.51),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 19 DAY), 34.50, 3.20, 13.50, 11.80, 0.70, 6.45, 90.70, 13.28),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 18 DAY), 32.10, 4.50, 12.40, 10.80, 0.99, 5.95, 86.00, 12.36),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 17 DAY), 19.80, 12.40, 7.20, 6.50, 2.73, 3.40, 44.50, 7.62),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 16 DAY), 28.90, 6.10, 11.10, 9.70, 1.34, 5.30, 78.90, 11.13),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 15 DAY), 31.50, 4.90, 12.20, 10.50, 1.08, 5.85, 84.40, 12.13),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 14 DAY), 33.20, 3.80, 13.10, 11.30, 0.84, 6.20, 88.60, 12.78),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 13 DAY), 26.80, 7.50, 10.20, 9.00, 1.65, 4.88, 72.00, 10.32),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 12 DAY), 29.40, 5.80, 11.50, 10.00, 1.28, 5.40, 80.30, 11.32),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 11 DAY), 30.80, 5.10, 12.00, 10.40, 1.12, 5.70, 83.40, 11.86),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 10 DAY), 35.10, 2.90, 13.80, 12.10, 0.64, 6.60, 91.70, 13.51),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 9 DAY), 27.50, 7.10, 10.60, 9.30, 1.56, 5.00, 74.20, 10.59),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 8 DAY), 24.20, 9.30, 9.10, 8.10, 2.05, 4.30, 61.60, 9.32),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 7 DAY), 32.70, 4.20, 12.70, 11.00, 0.92, 6.15, 87.20, 12.59),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 6 DAY), 30.40, 5.40, 11.70, 10.20, 1.19, 5.65, 82.20, 11.70),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 5 DAY), 31.90, 4.60, 12.30, 10.70, 1.01, 5.90, 85.60, 12.28),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 4 DAY), 25.10, 8.80, 9.40, 8.30, 1.94, 4.50, 65.00, 9.66),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 3 DAY), 34.00, 3.40, 13.40, 11.60, 0.75, 6.35, 90.00, 13.09),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 2 DAY), 32.50, 4.30, 12.60, 10.90, 0.95, 6.05, 86.80, 12.51),
(2, DATE_SUB(CURRENT_DATE, INTERVAL 1 DAY), 29.10, 6.00, 11.20, 9.80, 1.32, 5.35, 79.40, 11.20),
(2, CURRENT_DATE, 18.20, 4.10, 7.50, 5.20, 0.90, 3.40, 77.50, 7.01)
ON DUPLICATE KEY UPDATE solar_generated_kwh = VALUES(solar_generated_kwh), estimated_savings = VALUES(estimated_savings);

-- 9. Insert Initial Smart Energy Recommendations
INSERT INTO recommendations (id, user_id, device_id, rule_code, title, reason, priority, category, estimated_savings, status, created_at) VALUES
(1, 2, 1, 'HIGH_SOLAR_CHARGE_BATTERY', 'Solar production is high; charge the battery now.', 'Solar output exceeds household consumption by 2.75 kW. Directing excess clean energy to PowerVault L1 avoids purchasing electricity during upcoming peak hours.', 'HIGH', 'BATTERY', 1.85, 'NEW', DATE_SUB(NOW(), INTERVAL 15 MINUTE)),
(2, 2, NULL, 'PEAK_TARIFF_APPROACHING', 'Peak tariff starts soon; reduce non-essential load.', 'Afternoon Peak Demand tariff ($0.32/kWh) activates at 14:00. Pre-cooling living spaces and deferring heavy washing cycles saves estimated $1.20/day.', 'HIGH', 'TARIFF', 1.20, 'NEW', DATE_SUB(NOW(), INTERVAL 45 MINUTE)),
(3, 2, 2, 'BATTERY_RESERVE_LOW', 'Battery reserve is below 20%; preserve stored energy.', 'PowerVault Lithium L1 state of charge reached 18.5%. Critical backup reserve policy engaged to maintain critical lighting and refrigeration circuits.', 'HIGH', 'BATTERY', 0.00, 'VIEWED', DATE_SUB(NOW(), INTERVAL 1 DAY)),
(4, 4, 10, 'DEVICE_OFFLINE_MAINTENANCE', 'Device DEV-SP-004 is offline; schedule maintenance.', 'Auxiliary SunTracker Array has reported zero telemetry for >5 hours. Inverter communication bus handshake failed.', 'HIGH', 'MAINTENANCE', 3.50, 'NEW', DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(5, 3, 7, 'INVERTER_EFFICIENCY_DROP', 'Inverter DEV-INV-002 operating in maintenance mode.', 'SolarEdge HD-Wave reported thermal derating with 22% conversion efficiency loss. Service technician inspection advised.', 'MEDIUM', 'MAINTENANCE', 2.10, 'VIEWED', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(6, 2, 1, 'SELF_CONSUMPTION_OPT', 'Shift dishwasher or EV charging to daylight hours.', 'Historical solar generation regularly peaks between 11:30 and 13:45. Running high-consumption loads during this window increases self-consumption to 92%.', 'LOW', 'EFFICIENCY', 0.85, 'DISMISSED', DATE_SUB(NOW(), INTERVAL 4 DAY))
ON DUPLICATE KEY UPDATE title = VALUES(title);

-- 10. Insert Sample Maintenance Tickets
INSERT INTO maintenance_tickets (id, ticket_code, device_id, title, severity, description, assigned_to, status, created_at, updated_at, resolved_at) VALUES
(1, 'TCK-2026-001', 10, 'SunTracker Array telemetry timeout & offline status', 'CRITICAL', 'Device DEV-SP-004 has lost RS485 communication link with the central gateway. Physical wire harness and combiner box fuse inspection required.', 'Marcus Vance (Field Tech)', 'OPEN', DATE_SUB(NOW(), INTERVAL 5 HOUR), NOW(), NULL),
(2, 'TCK-2026-002', 7, 'Inverter scheduled thermal derating inspection', 'HIGH', 'Device DEV-INV-002 reported operating temperature >55°C. Clean cooling fans, check DC disconnect switch, and test MPPT tracker channel 2.', 'Elena Rostova (Electrical Lead)', 'IN_PROGRESS', DATE_SUB(NOW(), INTERVAL 1 DAY), NOW(), NULL),
(3, 'TCK-2026-003', 2, 'Annual battery capacity calibration and BMS firmware update', 'LOW', 'PowerVault Lithium L1 scheduled preventive maintenance cycle. Verify cell balance, terminal torque specs, and flash firmware v4.18.', 'Marcus Vance (Field Tech)', 'RESOLVED', DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)),
(4, 'TCK-2026-004', 1, 'Rooftop Solar Array dust & soiling efficiency inspection', 'MEDIUM', 'Array yield dropped 8% below expected irradiance model. Inspect panel surface for particulate accumulation and conduct DI water wash.', 'Priya Sharma (Solar Specialist)', 'CLOSED', DATE_SUB(NOW(), INTERVAL 12 DAY), DATE_SUB(NOW(), INTERVAL 8 DAY), DATE_SUB(NOW(), INTERVAL 8 DAY))
ON DUPLICATE KEY UPDATE title = VALUES(title);
