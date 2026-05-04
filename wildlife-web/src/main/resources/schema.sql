-- 野生动物红外相机监测系统数据库 schema

CREATE DATABASE IF NOT EXISTS wildlife_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE wildlife_db;

-- 用户表
CREATE TABLE IF NOT EXISTS t_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(100),
    email VARCHAR(100),
    phone VARCHAR(20),
    role VARCHAR(20) DEFAULT 'USER',
    enabled BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    INDEX idx_username (username),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 调查项目表
CREATE TABLE IF NOT EXISTS t_survey_project (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(200) NOT NULL,
    region VARCHAR(200),
    protected_area VARCHAR(200),
    principal_investigator VARCHAR(100),
    start_date DATE,
    end_date DATE,
    objective TEXT,
    status ENUM('PLANNING', 'ACTIVE', 'COMPLETED', 'DATA_ANALYSIS') DEFAULT 'PLANNING',
    project_code VARCHAR(50),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    INDEX idx_status (status),
    INDEX idx_project_code (project_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 相机站表
CREATE TABLE IF NOT EXISTS t_camera_station (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    project_id BIGINT,
    station_code VARCHAR(50) NOT NULL UNIQUE,
    location JSON,
    habitat_type ENUM('FOREST', 'GRASSLAND', 'WETLAND', 'DESERT', 'RIPARIAN', 'ROCKY'),
    canopy_cover INT,
    distance_to_water DOUBLE,
    distance_to_road DOUBLE,
    installation_date DATE,
    camera_model VARCHAR(100),
    camera_height INT,
    camera_angle DOUBLE,
    bait_type ENUM('NONE', 'CATNIP', 'FISH_OIL', 'SOUND_LURE') DEFAULT 'NONE',
    lure_description TEXT,
    status ENUM('ACTIVE', 'INACTIVE', 'MAINTENANCE', 'DAMAGED', 'STOLEN') DEFAULT 'ACTIVE',
    last_check_date DATE,
    last_image_date DATE,
    needs_maintenance BOOLEAN DEFAULT FALSE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    INDEX idx_project_id (project_id),
    INDEX idx_station_code (station_code),
    INDEX idx_status (status),
    INDEX idx_needs_maintenance (needs_maintenance)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 相机部署表
CREATE TABLE IF NOT EXISTS t_camera_deployment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    station_id BIGINT NOT NULL,
    camera_id VARCHAR(50) NOT NULL,
    start_date DATE,
    end_date DATE,
    sd_card_capacity_gb INT,
    battery_type VARCHAR(50),
    settings JSON,
    status ENUM('ACTIVE', 'RETRIEVED', 'FAILED') DEFAULT 'ACTIVE',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    INDEX idx_station_id (station_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 野生动物图像表
CREATE TABLE IF NOT EXISTS t_wildlife_image (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    deployment_id BIGINT,
    station_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500),
    thumbnail_path VARCHAR(500),
    capture_date DATE,
    capture_time TIME,
    file_size BIGINT,
    image_type ENUM('PHOTO', 'VIDEO') DEFAULT 'PHOTO',
    duration_seconds INT,
    temperature DOUBLE,
    moon_phase ENUM('NEW_MOON', 'WAXING_CRESCENT', 'FIRST_QUARTER', 'WAXING_GIBBOUS', 'FULL_MOON', 'WANING_GIBBOUS', 'LAST_QUARTER', 'WANING_CRESCENT'),
    trigger_type ENUM('MOTION', 'TIME_LAPSE', 'MANUAL') DEFAULT 'MOTION',
    image_group VARCHAR(50),
    has_identification BOOLEAN DEFAULT FALSE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    INDEX idx_station_id (station_id),
    INDEX idx_deployment_id (deployment_id),
    INDEX idx_capture_date (capture_date),
    INDEX idx_image_group (image_group),
    INDEX idx_has_identification (has_identification)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 物种表
CREATE TABLE IF NOT EXISTS t_species (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    common_name VARCHAR(100) NOT NULL,
    scientific_name VARCHAR(200) NOT NULL,
    family VARCHAR(100),
    order_name VARCHAR(100),
    conservation_status ENUM('LC', 'NT', 'VU', 'EN', 'CR', 'EW', 'EX') DEFAULT 'LC',
    body_size ENUM('SMALL', 'MEDIUM', 'LARGE'),
    activity_pattern ENUM('DIURNAL', 'NOCTURNAL', 'CREPUSCULAR', 'CATHMERAL'),
    description TEXT,
    images JSON,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    INDEX idx_common_name (common_name),
    INDEX idx_scientific_name (scientific_name),
    INDEX idx_conservation_status (conservation_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 物种识别表
CREATE TABLE IF NOT EXISTS t_species_identification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    image_id BIGINT NOT NULL,
    species_id BIGINT,
    common_name VARCHAR(100),
    scientific_name VARCHAR(200),
    individual_count INT DEFAULT 1,
    age_class ENUM('ADULT', 'SUBADULT', 'JUVENILE', 'UNKNOWN') DEFAULT 'UNKNOWN',
    sex ENUM('MALE', 'FEMALE', 'UNKNOWN') DEFAULT 'UNKNOWN',
    behavior ENUM('FEEDING', 'RESTING', 'MOVING', 'MATING', 'TERRITORIAL', 'GROOMING', 'DRINKING'),
    identification_method ENUM('HUMAN', 'AI_ASSISTED') DEFAULT 'HUMAN',
    confidence ENUM('HIGH', 'MEDIUM', 'LOW'),
    identified_by VARCHAR(100),
    identified_at DATETIME,
    verified ENUM('YES', 'NO') DEFAULT 'NO',
    verified_by VARCHAR(100),
    verified_at DATETIME,
    notes TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    INDEX idx_image_id (image_id),
    INDEX idx_species_id (species_id),
    INDEX idx_verified (verified),
    INDEX idx_identified_at (identified_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 站点巡检表
CREATE TABLE IF NOT EXISTS t_station_visit (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    station_id BIGINT NOT NULL,
    visit_date DATE NOT NULL,
    visitor_id BIGINT,
    purpose ENUM('SETUP', 'MAINTENANCE', 'RETRIEVAL', 'DATA_DOWNLOAD'),
    camera_status VARCHAR(200),
    battery_level INT,
    sd_card_status VARCHAR(200),
    sd_card_used_gb DOUBLE,
    images_replaced BOOLEAN DEFAULT FALSE,
    batteries_replaced BOOLEAN DEFAULT FALSE,
    notes TEXT,
    wildlife_signs JSON,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    INDEX idx_station_id (station_id),
    INDEX idx_visit_date (visit_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 活动节律分析表
CREATE TABLE IF NOT EXISTS t_activity_pattern_analysis (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    species_id BIGINT NOT NULL,
    project_id BIGINT,
    station_id BIGINT,
    total_detections INT DEFAULT 0,
    diurnal_percent DOUBLE,
    nocturnal_percent DOUBLE,
    crepuscular_percent DOUBLE,
    peak_activity_hour INT,
    seasonal_pattern JSON,
    analyzed_at DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    INDEX idx_species_id (species_id),
    INDEX idx_project_id (project_id),
    INDEX idx_station_id (station_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
