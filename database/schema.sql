-- ============================================================================
-- Solar Energy Monitoring System
-- Database Schema Definition (MySQL 8.0+ / H2 Compatible DDL)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS solar_db;
USE solar_db;

-- 1. Users Table
-- Stores system administrators and residential homeowners
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL, -- 'ADMIN', 'HOMEOWNER'
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    active BOOLEAN DEFAULT TRUE,
    INDEX idx_user_email (email),
    INDEX idx_user_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Devices Table
-- Physical hardware registered: solar panels, batteries, inverters, smart meters
CREATE TABLE IF NOT EXISTS devices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(30) NOT NULL, -- 'SOLAR_PANEL', 'BATTERY', 'INVERTER', 'SMART_METER'
    location VARCHAR(150) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ONLINE', -- 'ONLINE', 'OFFLINE', 'MAINTENANCE'
    capacity_kw DECIMAL(8,2) NOT NULL DEFAULT 5.00,
    owner_id BIGINT NULL,
    installed_on DATE NOT NULL,
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_device_owner (owner_id),
    INDEX idx_device_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Energy Readings Table
-- High-frequency time-series telemetry records
CREATE TABLE IF NOT EXISTS energy_readings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id BIGINT NOT NULL,
    reading_time TIMESTAMP NOT NULL,
    production_kw DECIMAL(8,3) NOT NULL DEFAULT 0.000,
    consumption_kw DECIMAL(8,3) NOT NULL DEFAULT 0.000,
    battery_percent DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    FOREIGN KEY (device_id) REFERENCES devices(id) ON DELETE CASCADE,
    INDEX idx_device_time (device_id, reading_time),
    INDEX idx_reading_time (reading_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Storage Status Table
-- Detailed diagnostic state for battery storage units
CREATE TABLE IF NOT EXISTS storage_status (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id BIGINT NOT NULL UNIQUE,
    charge_percent DECIMAL(5,2) NOT NULL,
    state VARCHAR(30) NOT NULL, -- 'CHARGING', 'DISCHARGING', 'IDLE', 'STANDBY'
    health_percent DECIMAL(5,2) NOT NULL DEFAULT 100.00,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (device_id) REFERENCES devices(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. Alerts Table
-- Event logs, safety warnings and system threshold violations
CREATE TABLE IF NOT EXISTS alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    device_id BIGINT NULL,
    severity VARCHAR(20) NOT NULL, -- 'INFO', 'WARNING', 'CRITICAL'
    message VARCHAR(255) NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (device_id) REFERENCES devices(id) ON DELETE SET NULL,
    INDEX idx_user_unread (user_id, is_read),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. System Settings Table
-- Global thresholds and operational configurations
CREATE TABLE IF NOT EXISTS system_settings (
    setting_key VARCHAR(50) PRIMARY KEY,
    setting_value VARCHAR(255) NOT NULL,
    updated_by BIGINT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (updated_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 7. Tariff Periods Table
-- Time-of-Use electricity pricing schedule (Off-Peak, Standard, Peak)
CREATE TABLE IF NOT EXISTS tariff_periods (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    rate_per_kwh DECIMAL(6,4) NOT NULL,
    category VARCHAR(20) NOT NULL DEFAULT 'STANDARD', -- 'OFF_PEAK', 'STANDARD', 'PEAK'
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_tariff_active (is_active),
    INDEX idx_tariff_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 8. Energy Summaries Table
-- Daily rollups of production, consumption, battery flow, costs, savings, and sustainability metrics
CREATE TABLE IF NOT EXISTS energy_summaries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    summary_date DATE NOT NULL,
    solar_generated_kwh DECIMAL(10,3) NOT NULL DEFAULT 0.000,
    grid_consumed_kwh DECIMAL(10,3) NOT NULL DEFAULT 0.000,
    battery_charge_kwh DECIMAL(10,3) NOT NULL DEFAULT 0.000,
    battery_discharge_kwh DECIMAL(10,3) NOT NULL DEFAULT 0.000,
    estimated_cost DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    estimated_savings DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    self_consumption_pct DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    co2_avoided_kg DECIMAL(10,3) NOT NULL DEFAULT 0.000,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_owner_date (owner_id, summary_date),
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_summary_owner_date (owner_id, summary_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 9. Recommendations Table
-- Smart Energy Planner actionable rule-based recommendations
CREATE TABLE IF NOT EXISTS recommendations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    device_id BIGINT NULL,
    rule_code VARCHAR(50) NOT NULL,
    title VARCHAR(150) NOT NULL,
    reason TEXT NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM', -- 'LOW', 'MEDIUM', 'HIGH'
    category VARCHAR(30) NOT NULL DEFAULT 'EFFICIENCY', -- 'EFFICIENCY', 'BATTERY', 'TARIFF', 'MAINTENANCE'
    estimated_savings DECIMAL(8,2) DEFAULT 0.00,
    status VARCHAR(20) NOT NULL DEFAULT 'NEW', -- 'NEW', 'VIEWED', 'DISMISSED'
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (device_id) REFERENCES devices(id) ON DELETE SET NULL,
    INDEX idx_rec_user_status (user_id, status),
    INDEX idx_rec_priority (priority)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 10. Maintenance Tickets Table
-- Hardware maintenance tickets, diagnostic logs, and service tracking
CREATE TABLE IF NOT EXISTS maintenance_tickets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_code VARCHAR(50) NOT NULL UNIQUE,
    device_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    severity VARCHAR(20) NOT NULL DEFAULT 'MEDIUM', -- 'LOW', 'MEDIUM', 'HIGH', 'CRITICAL'
    description TEXT NOT NULL,
    assigned_to VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN', -- 'OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED'
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL,
    FOREIGN KEY (device_id) REFERENCES devices(id) ON DELETE CASCADE,
    INDEX idx_ticket_device (device_id),
    INDEX idx_ticket_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
