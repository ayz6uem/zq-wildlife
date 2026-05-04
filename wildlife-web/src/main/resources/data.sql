-- 初始化数据

-- 管理员用户 (密码: admin123)
INSERT INTO t_user (username, password, real_name, email, role, enabled) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', 'admin@wildlife.com', 'ADMIN', TRUE),
('manager', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '项目负责人', 'manager@wildlife.com', 'PROJECT_MANAGER', TRUE),
('fieldworker', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '野外工作人员', 'field@wildlife.com', 'FIELD_WORKER', TRUE);

-- 示例项目
INSERT INTO t_survey_project (name, region, protected_area, principal_investigator, start_date, status, project_code, objective) VALUES
('东北虎豹监测项目', '东北', '东北虎豹国家公园', '张研究员', '2024-01-01', 'ACTIVE', 'TIGER-2024', '监测东北虎豹种群分布和活动规律'),
('大熊猫栖息地监测', '四川', '卧龙国家级自然保护区', '李教授', '2024-02-15', 'ACTIVE', 'PANDA-2024', '调查大熊猫栖息地利用情况');

-- 示例物种数据
INSERT INTO t_species (common_name, scientific_name, family, order_name, conservation_status, body_size, activity_pattern, description) VALUES
('东北虎', 'Panthera tigris altaica', 'Felidae', 'Carnivora', 'EN', 'LARGE', 'NOCTURNAL', '中国国家一级保护动物，世界上体型最大的老虎亚种'),
('东北豹', 'Panthera pardus orientalis', 'Felidae', 'Carnivora', 'CR', 'LARGE', 'NOCTURNAL', '远东豹，极危物种，主要分布于俄罗斯远东和中国东北'),
('大熊猫', 'Ailuropoda melanoleuca', 'Ursidae', 'Carnivora', 'VU', 'LARGE', 'CREPUSCULAR', '中国国宝，以竹子为主食的珍稀动物'),
('梅花鹿', 'Cervus nippon', 'Cervidae', 'Artiodactyla', 'LC', 'MEDIUM', 'CREPUSCULAR', '中型鹿类，雄性有角'),
('野猪', 'Sus scrofa', 'Suidae', 'Artiodactyla', 'LC', 'MEDIUM', 'NOCTURNAL', '常见的野生偶蹄动物'),
('黄鼬', 'Mustela sibirica', 'Mustelidae', 'Carnivora', 'LC', 'SMALL', 'NOCTURNAL', '俗称黄鼠狼，小型食肉动物'),
('野兔', 'Lepus sinensis', 'Leporidae', 'Lagomorpha', 'LC', 'SMALL', 'NOCTURNAL', '常见的野生兔类'),
('环颈雉', 'Phasianus colchicus', 'Phasianidae', 'Galliformes', 'LC', 'MEDIUM', 'DIURNAL', '俗称野鸡，雄鸟羽毛艳丽');

-- 示例相机站
INSERT INTO t_camera_station (project_id, station_code, location, habitat_type, canopy_cover, distance_to_water, distance_to_road, installation_date, camera_model, camera_height, status, needs_maintenance) VALUES
(1, 'TIGER-NE-001', '{"longitude": 130.95, "latitude": 43.8, "elevation": 580}', 'FOREST', 85, 1200, 3500, '2024-01-15', 'Browning Spec Ops', 80, 'ACTIVE', FALSE),
(1, 'TIGER-NE-002', '{"longitude": 131.0, "latitude": 43.75, "elevation": 620}', 'FOREST', 90, 800, 4200, '2024-01-20', 'Reconyx HyperFire', 75, 'ACTIVE', FALSE),
(1, 'TIGER-NE-003', '{"longitude": 131.1, "latitude": 43.85, "elevation": 540}', 'RIPARIAN', 70, 150, 2800, '2024-02-01', 'Browning Recon Force', 90, 'ACTIVE', FALSE),
(2, 'PANDA-SC-001', '{"longitude": 103.0, "latitude": 30.9, "elevation": 2500}', 'FOREST', 95, 2000, 8000, '2024-02-20', 'Browning Spec Ops', 85, 'ACTIVE', FALSE),
(2, 'PANDA-SC-002', '{"longitude": 103.1, "latitude": 30.85, "elevation": 2800}', 'FOREST', 92, 1500, 7500, '2024-03-01', 'Reconyx HyperFire', 80, 'MAINTENANCE', TRUE);

-- 示例相机部署
INSERT INTO t_camera_deployment (station_id, camera_id, start_date, sd_card_capacity_gb, battery_type, settings, status) VALUES
(1, 'CAM-001', '2024-01-15', 128, 'AA-LITHIUM', '{"sensitivity": "HIGH", "burstCount": 3, "videoLength": 10}', 'ACTIVE'),
(2, 'CAM-002', '2024-01-20', 256, 'AA-LITHIUM', '{"sensitivity": "MEDIUM", "burstCount": 3, "videoLength": 15}', 'ACTIVE'),
(3, 'CAM-003', '2024-02-01', 128, 'AA-ALKALINE', '{"sensitivity": "HIGH", "burstCount": 5, "videoLength": 10}', 'ACTIVE'),
(4, 'CAM-004', '2024-02-20', 256, 'AA-LITHIUM', '{"sensitivity": "MEDIUM", "burstCount": 3, "videoLength": 20}', 'ACTIVE');
