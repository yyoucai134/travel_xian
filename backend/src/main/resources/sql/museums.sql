-- 创建博物馆表
CREATE TABLE IF NOT EXISTS museums (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '博物馆ID',
    name VARCHAR(255) NOT NULL COMMENT '博物馆名称',
    address VARCHAR(500) NOT NULL COMMENT '博物馆地址',
    contact VARCHAR(100) COMMENT '联系方式',
    opening_hours VARCHAR(255) NOT NULL COMMENT '开放时间',
    ticket_price VARCHAR(100) COMMENT '票价信息',
    description TEXT COMMENT '博物馆简介',
    image_url VARCHAR(500) COMMENT '博物馆图片',
    max_daily_visitors INT DEFAULT 1000 COMMENT '每日最大预约人数',
    status VARCHAR(20) DEFAULT '开放' COMMENT '状态（开放/闭馆）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_name (name),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='博物馆表';

-- 创建博物馆预约时段表
CREATE TABLE IF NOT EXISTS museum_schedules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '时段ID',
    museum_id BIGINT NOT NULL COMMENT '博物馆ID',
    date DATE NOT NULL COMMENT '预约日期',
    time_slot VARCHAR(50) NOT NULL COMMENT '预约时段（如：09:00-11:00）',
    capacity INT NOT NULL COMMENT '该时段可预约人数',
    remaining INT NOT NULL COMMENT '剩余可预约人数',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (museum_id) REFERENCES museums(id) ON DELETE CASCADE,
    UNIQUE KEY idx_museum_date_time (museum_id, date, time_slot),
    INDEX idx_date (date),
    INDEX idx_museum_id (museum_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='博物馆预约时段表';

-- 创建预约记录表
CREATE TABLE IF NOT EXISTS reservations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '预约ID',
    museum_id BIGINT NOT NULL COMMENT '博物馆ID',
    schedule_id BIGINT NOT NULL COMMENT '预约时段ID',
    name VARCHAR(50) NOT NULL COMMENT '预约人姓名',
    phone VARCHAR(20) NOT NULL COMMENT '预约人手机号',
    id_card VARCHAR(20) COMMENT '预约人身份证号',
    visitors INT DEFAULT 1 COMMENT '预约人数',
    reservation_code VARCHAR(50) NOT NULL COMMENT '预约码',
    status VARCHAR(20) DEFAULT '待核销' COMMENT '状态（待核销/已核销/已取消）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (museum_id) REFERENCES museums(id) ON DELETE CASCADE,
    FOREIGN KEY (schedule_id) REFERENCES museum_schedules(id) ON DELETE CASCADE,
    UNIQUE KEY idx_reservation_code (reservation_code),
    INDEX idx_museum_id (museum_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约记录表';

-- 插入模拟博物馆数据
INSERT INTO museums (name, address, contact, opening_hours, ticket_price, description, image_url, max_daily_visitors, status) VALUES
('陕西历史博物馆', '西安市雁塔区小寨东路91号', '029-85269547', '周二至周日 09:00-17:30（16:30停止入场），周一闭馆（国家法定节假日除外）', '免费（需预约）', '陕西历史博物馆是中国第一座大型现代化国家级博物馆，被誉为“古都明珠，华夏宝库”。', 'https://example.com/sxhm.jpg', 5000, '开放'),
('秦始皇兵马俑博物馆', '西安市临潼区秦始皇陵以东1.5公里处', '029-81399127', '全年 08:30-17:30（16:30停止售票）', '120元', '秦始皇兵马俑博物馆是中国第一个封建皇帝秦始皇嬴政的陵园中一处大型从葬坑，被誉为“世界第八大奇迹”。', 'https://example.com/bmy.jpg', 8000, '开放'),
('西安博物院', '西安市碑林区友谊西路72号', '029-87891888', '周二至周日 09:00-17:30（16:30停止入场），周一闭馆（国家法定节假日除外）', '免费（需预约）', '西安博物院是一座集博物馆、名胜古迹、城市园林为一体的博物馆。', 'https://example.com/xabwy.jpg', 3000, '开放'),
('西安半坡博物馆', '西安市灞桥区半坡路155号', '029-83512807', '周二至周日 08:30-17:30，周一闭馆（国家法定节假日除外）', '65元', '西安半坡博物馆是中国第一座史前遗址博物馆，展示了距今6000多年前的半坡先民生活场景。', 'https://example.com/bpwg.jpg', 2000, '开放'),
('陕西自然博物馆', '西安市雁塔区长安南路88号', '029-85331368', '周二至周日 09:00-17:00（16:30停止入场），周一闭馆（国家法定节假日除外）', '30元', '陕西自然博物馆是一座以展示自然科学为主的综合性博物馆。', 'https://example.com/zrbwg.jpg', 1500, '开放');

-- 插入模拟预约时段数据（未来7天的时段）
SET @museum_ids = '1,2,3,4,5';
SET @start_date = CURDATE();

-- 生成未来7天的预约时段
INSERT INTO museum_schedules (museum_id, date, time_slot, capacity, remaining)
SELECT 
    museum_id,
    DATE_ADD(@start_date, INTERVAL day_offset DAY) AS date,
    time_slot,
    CASE 
        WHEN museum_id = 1 THEN 1000
        WHEN museum_id = 2 THEN 1500
        WHEN museum_id = 3 THEN 800
        WHEN museum_id = 4 THEN 500
        WHEN museum_id = 5 THEN 400
        ELSE 500
    END AS capacity,
    CASE 
        WHEN museum_id = 1 THEN 1000
        WHEN museum_id = 2 THEN 1500
        WHEN museum_id = 3 THEN 800
        WHEN museum_id = 4 THEN 500
        WHEN museum_id = 5 THEN 400
        ELSE 500
    END AS remaining
FROM (
    SELECT 1 AS museum_id UNION ALL
    SELECT 2 AS museum_id UNION ALL
    SELECT 3 AS museum_id UNION ALL
    SELECT 4 AS museum_id UNION ALL
    SELECT 5 AS museum_id
) museums,
(
    SELECT 0 AS day_offset UNION ALL
    SELECT 1 AS day_offset UNION ALL
    SELECT 2 AS day_offset UNION ALL
    SELECT 3 AS day_offset UNION ALL
    SELECT 4 AS day_offset UNION ALL
    SELECT 5 AS day_offset UNION ALL
    SELECT 6 AS day_offset
) days,
(
    SELECT '09:00-11:00' AS time_slot UNION ALL
    SELECT '11:00-13:00' AS time_slot UNION ALL
    SELECT '13:00-15:00' AS time_slot UNION ALL
    SELECT '15:00-17:00' AS time_slot
) time_slots
WHERE NOT (WEEKDAY(DATE_ADD(@start_date, INTERVAL day_offset DAY)) = 0 AND museum_id IN (1,3,4)); -- 周一闭馆的博物馆

-- 插入模拟预约记录
INSERT INTO reservations (museum_id, schedule_id, name, phone, id_card, visitors, reservation_code, status) VALUES
(1, 1, '张三', '13800138000', '110101199001010001', 2, 'RES202604140001', '待核销'),
(1, 1, '李四', '13900139000', '110101199002020002', 1, 'RES202604140002', '待核销'),
(2, 5, '王五', '13700137000', '110101199003030003', 3, 'RES202604140003', '已核销'),
(3, 9, '赵六', '13600136000', '110101199004040004', 2, 'RES202604140004', '已取消'),
(4, 13, '孙七', '13500135000', '110101199005050005', 1, 'RES202604140005', '待核销');

-- 更新预约时段的剩余名额
UPDATE museum_schedules s
SET s.remaining = s.remaining - (
    SELECT COALESCE(SUM(r.visitors), 0)
    FROM reservations r
    WHERE r.schedule_id = s.id AND r.status = '待核销'
)
WHERE s.id IN (1, 5, 9, 13);