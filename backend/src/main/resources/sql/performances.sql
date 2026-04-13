-- 创建文艺演出表
CREATE TABLE IF NOT EXISTS performances (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '演出ID',
    title VARCHAR(255) NOT NULL COMMENT '演出名称',
    category VARCHAR(50) NOT NULL COMMENT '演出类型（音乐会/戏剧/展览等）',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间（如展览）',
    venue VARCHAR(255) NOT NULL COMMENT '演出地点',
    venue_address VARCHAR(255) COMMENT '场馆地址',
    price_range VARCHAR(100) COMMENT '价格区间',
    remaining_tickets INT DEFAULT 0 COMMENT '剩余票数',
    ticket_url VARCHAR(500) COMMENT '购票链接',
    description TEXT COMMENT '演出简介',
    image_url VARCHAR(500) COMMENT '演出海报图片',
    status VARCHAR(20) DEFAULT '在售' COMMENT '状态（在售/售罄/已结束）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category (category),
    INDEX idx_start_time (start_time),
    INDEX idx_venue (venue),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文艺演出表';

-- 插入模拟演出数据
INSERT INTO performances (title, category, start_time, end_time, venue, venue_address, price_range, remaining_tickets, ticket_url, description, status) VALUES
('2026西安国际音乐节', '音乐', '2026-04-15 19:30:00', '2026-04-22 21:00:00', '西安音乐厅', '西安市雁塔区雁塔南路1号', '180-880元', 500, 'https://www.damai.cn/', '为期一周的国际音乐节，邀请国内外知名音乐家参演，带来精彩的古典音乐盛宴。', '在售'),
('陕西民间艺术展', '展览', '2026-04-10 09:00:00', '2026-04-20 17:00:00', '陕西历史博物馆', '西安市雁塔区小寨东路91号', '免费', 0, 'https://www.sxhm.com/', '展示陕西地区传统民间艺术，包括剪纸、泥塑、皮影等非物质文化遗产。', '在售'),
('大唐芙蓉园灯会', '活动', '2026-04-01 18:00:00', '2026-04-30 22:00:00', '大唐芙蓉园', '西安市雁塔区芙蓉西路99号', '60元', 1200, 'https://www.tangparadise.com/', '春季灯会，展示各种主题的花灯，重现大唐盛世的繁华景象。', '在售'),
('西安书法名家作品展', '展览', '2026-04-12 09:00:00', '2026-04-22 17:00:00', '西安美术学院美术馆', '西安市雁塔区含光路南段100号', '免费', 0, 'https://www.xafa.edu.cn/', '展示西安本地书法名家的作品，包括楷书、行书、草书等多种书体。', '在售'),
('秦腔经典剧目演出', '戏剧', '2026-04-18 19:30:00', '2026-04-18 21:30:00', '陕西大剧院', '西安市碑林区长安北路18号', '120-380元', 300, 'https://www.sndy.com/', '秦腔经典剧目《三滴血》《火焰驹》等精彩演出，感受陕西传统戏曲魅力。', '在售'),
('西安交响乐团春季音乐会', '音乐', '2026-04-25 19:30:00', '2026-04-25 21:30:00', '西安音乐厅', '西安市雁塔区雁塔南路1号', '80-280元', 450, 'https://www.xso.com.cn/', '西安交响乐团春季音乐会，演奏贝多芬、莫扎特等经典作品。', '在售'),
('丝绸之路文物展', '展览', '2026-04-15 09:00:00', '2026-05-15 17:00:00', '陕西历史博物馆', '西安市雁塔区小寨东路91号', '30元', 800, 'https://www.sxhm.com/', '丝绸之路文物展，展示丝路沿线的珍贵文物，重现古代丝绸之路的辉煌。', '在售'),
('大唐不夜城灯光秀', '活动', '2026-04-01 19:00:00', '2026-04-30 23:00:00', '大唐不夜城', '西安市雁塔区雁塔南路', '免费', 0, 'https://www.greattang.com/', '大唐不夜城灯光秀，每晚定时上演，感受盛唐夜景的绚丽多彩。', '在售'),
('陕西皮影戏表演', '戏剧', '2026-04-20 14:00:00', '2026-04-20 16:00:00', '西安民俗博物馆', '西安市碑林区书院门', '50元', 150, 'https://www.xafolk.com/', '陕西皮影戏表演，传统皮影戏《白蛇传》《西游记》等经典剧目。', '在售'),
('西安现代艺术展', '展览', '2026-04-18 10:00:00', '2026-04-28 18:00:00', '西安美术馆', '西安市碑林区长安北路14号', '40元', 600, 'https://www.xaart.com/', '西安现代艺术展，展示当代艺术家的绘画、雕塑、装置艺术作品。', '在售');