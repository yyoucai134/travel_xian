-- 禁用外键约束
SET FOREIGN_KEY_CHECKS = 0;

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
    time_slot VARCHAR(50) NOT NULL COMMENT '预约时段（如：09:00-12:00）',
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

-- 插入博物馆数据
INSERT INTO museums (name, address, contact, opening_hours, ticket_price, description, image_url, max_daily_visitors, status) VALUES
('陕西历史博物馆', '西安市雁塔区小寨东路91号', '029-85269547', '旺季(3月15日-11月14日) 08:30-18:00(16:30停止入场)，淡季(11月15日-次年3月14日) 09:00-17:30(16:00停止入场)，周一闭馆', '基本陈列馆免费（需预约）；大唐遗宝展30元；唐代壁画珍品馆270元', '陕西历史博物馆是中国第一座大型现代化国家级博物馆，被誉为"古都明珠，华夏宝库"。', 'https://imgcdn.xianiuhui.com/sxhm.jpg', 5000, '开放'),
('秦始皇兵马俑博物馆', '西安市临潼区秦始皇陵以东1.5公里处', '029-81399127', '旺季(3月16日-11月15日) 08:30-18:30(17:00停止入园)，淡季(11月16日-次年3月15日) 08:30-18:00(16:30停止入园)', '120元/人（含兵马俑+丽山园）', '秦始皇兵马俑博物馆是中国第一个封建皇帝秦始皇嬴政的陵园中一处大型从葬坑，被誉为"世界第八大奇迹"。', 'https://imgcdn.xianiuhui.com/bmy.jpg', 8000, '开放'),
('西安博物院', '西安市碑林区友谊西路72号', '029-87891888', '周二至周日 08:30-18:00(17:00停止入场)，周一闭馆（国家法定节假日除外）', '免费（需预约）', '西安博物院是一座集博物馆、名胜古迹、城市园林为一体的博物馆。', 'https://imgcdn.xianiuhui.com/xabwy.jpg', 3000, '开放'),
('西安半坡博物馆', '西安市灞桥区半坡路155号', '029-83512807', '周二至周日 08:30-17:30，周一闭馆（国家法定节假日除外）', '65元/人', '西安半坡博物馆是中国第一座史前遗址博物馆，展示了距今6000多年前的半坡先民生活场景。', 'https://imgcdn.xianiuhui.com/bpwg.jpg', 2000, '开放'),
('陕西自然博物馆', '西安市雁塔区长安南路88号', '029-85331368', '周二至周日 09:00-17:00（16:30停止入场），周一闭馆（国家法定节假日除外）', '30元/人', '陕西自然博物馆是一座以展示自然科学为主的综合性博物馆。', 'https://imgcdn.xianiuhui.com/zrbwg.jpg', 1500, '开放'),
('西安碑林博物馆', '西安市碑林区三学街15号', '029-87210764', '9:00开馆，17:00停止检票，18:30闭馆', '85元/人次（2025年5月起执行）', '西安碑林博物馆是一座以收藏、研究和展示历代碑刻、墓志及石刻艺术品为主的专题博物馆。', 'https://imgcdn.xianiuhui.com/blbwg.jpg', 3000, '开放'),
('长安云·秦岭昆虫博物馆', '西安市长安区秦岭山脉', '029-88888888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示秦岭地区丰富的昆虫多样性。', 'https://imgcdn.xianiuhui.com/cly.jpg', 1000, '开放'),
('西安中国书法艺术博物馆', '西安市未央区凤城八路', '029-86188888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示中国书法艺术的发展历程和珍贵作品。', 'https://imgcdn.xianiuhui.com/sfyb.jpg', 800, '开放'),
('西安市民俗博物馆', '西安市新城区北新街', '029-87444444', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示西安地区的民俗文化和传统技艺。', 'https://imgcdn.xianiuhui.com/msbwg.jpg', 800, '开放'),
('青龙寺遗址博物馆', '西安市雁塔区雁翔路', '029-85533333', '周二至周日 08:30-17:30，周一闭馆', '免费（需预约）', '展示青龙寺遗址考古发掘成果和佛教文化。', 'https://imgcdn.xianiuhui.com/qlsb.jpg', 1500, '开放'),
('陕西唐三彩艺术博物馆', '西安市碑林区建设路', '029-82288888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示唐代三彩陶俑艺术珍品。', 'https://imgcdn.xianiuhui.com/stsc.jpg', 800, '开放'),
('大唐西市博物馆', '西安市莲湖区劳动南路', '029-88628888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示大唐西市遗址出土文物和丝路文化。', 'https://imgcdn.xianiuhui.com/dtxs.jpg', 1200, '开放'),
('陕西省美术博物馆', '西安市碑林区长安北路', '029-87856666', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示陕西地区美术作品和当代艺术。', 'https://imgcdn.xianiuhui.com/sfsmb.jpg', 1000, '开放'),
('西安市钟鼓楼博物馆', '西安市钟楼', '029-87276432', '8:30-20:30（旺季），8:30-18:00（淡季）', '35元/人（钟楼），40元/人（鼓楼）', '西安钟鼓楼是明代建筑的代表，两楼遥相呼应。', 'https://imgcdn.xianiuhui.com/zglb.jpg', 2000, '开放'),
('陕西戏曲非遗博物馆', '西安市雁塔区雁塔路', '029-85558888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示陕西戏曲艺术和非遗保护成果。', 'https://imgcdn.xianiuhui.com/xqfb.jpg', 600, '开放'),
('西安非物质文化遗产博物馆', '西安市雁塔区雁翔路', '029-85522222', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示西安地区丰富的非物质文化遗产。', 'https://imgcdn.xianiuhui.com/fzbzw.jpg', 800, '开放'),
('老西安油画博物馆', '西安市新城区解放路', '029-87455555', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示西安本土油画家的创作成果。', 'https://imgcdn.xianiuhui.com/lxayh.jpg', 500, '开放'),
('西安电影制片厂西影电影博物馆', '西安市雁塔区雁塔路', '029-85538888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示中国电影发展历程和西安电影制片厂的历史。', 'https://imgcdn.xianiuhui.com/xyb.jpg', 1000, '开放'),
('亮宝楼艺术博物馆', '西安市雁塔区雁塔路', '029-85538888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示古代艺术品和珍贵文物。', 'https://imgcdn.xianiuhui.com/lbl.jpg', 800, '开放'),
('第四军医大学口腔医学博物馆', '西安市新城区长乐西路', '029-84775555', '周二至周六 09:00-17:00，周日周一闭馆', '免费', '展示口腔医学发展历史和珍贵资料。', 'https://imgcdn.xianiuhui.com/kqb.jpg', 300, '开放'),
('汉景帝阳陵博物院', '西安市未央区机场路', '029-86555555', '周二至周日 08:30-17:00，周一闭馆', '免费（需预约）', '展示汉景帝阳陵遗址和出土文物。', 'https://imgcdn.xianiuhui.com/hlyd.jpg', 2000, '开放'),
('西安曲江艺术博物馆', '西安市雁塔区雁塔南路', '029-85538888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示古代艺术珍品和现代艺术作品。', 'https://imgcdn.xianiuhui.com/qjbwg.jpg', 1000, '开放'),
('陕西汉唐石刻博物馆', '西安市长安区神舟三路', '029-85688888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示汉唐时期的石刻艺术品。', 'https://imgcdn.xianiuhui.com/htsk.jpg', 800, '开放'),
('西安柴窑文化博物馆', '西安市莲湖区大庆路', '029-88666666', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示西安柴窑的历史和文化。', 'https://imgcdn.xianiuhui.com/cyb.jpg', 500, '开放'),
('陕西元阳文化博物馆', '西安市雁塔区丈八北路', '029-88856666', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示陕西传统文化和民俗。', 'https://imgcdn.xianiuhui.com/yywh.jpg', 600, '开放'),
('西安市明清皮影艺术博物馆', '西安市碑林区文艺路', '029-87855555', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示明清时期皮影艺术珍品。', 'https://imgcdn.xianiuhui.com/pyys.jpg', 500, '开放'),
('西安交通大学陕西秦腔博物馆', '西安市碑林区咸宁西路', '029-82668888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示秦腔艺术的发展历史和珍贵资料。', 'https://imgcdn.xianiuhui.com/qxb.jpg', 800, '开放'),
('长安大学雁塔校区地质博物馆', '西安市雁塔区雁塔路', '029-82338888', '周二至周五 09:00-17:00，周六周日闭馆', '免费', '展示地质矿产标本和地球科学知识。', 'https://imgcdn.xianiuhui.com/dzb.jpg', 400, '开放'),
('陕西体育博物馆', '西安市雁塔区丈八东路', '029-88558888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示陕西体育发展历史和成就。', 'https://imgcdn.xianiuhui.com/tyb.jpg', 600, '开放'),
('西安高陵奇石博物馆', '西安市高陵区东环路', '029-86928888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示各类观赏石和奇石精品。', 'https://imgcdn.xianiuhui.com/qsb.jpg', 500, '开放'),
('西安户邑民间艺术博物馆', '西安市鄠邑区画展路', '029-84888888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示户县地区的民间艺术精品。', 'https://imgcdn.xianiuhui.com/hymb.jpg', 500, '开放'),
('西安兵器展览馆', '西安市灞桥区柳雪路', '029-83558888', '周二至周日 09:00-17:00，周一闭馆', '30元/人', '展示各类武器装备和军事文化。', 'https://imgcdn.xianiuhui.com/bqzl.jpg', 800, '开放'),
('陕西考古博物馆', '西安市长安区文苑南路', '029-85558888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示陕西考古发掘成果和出土文物。', 'https://imgcdn.xianiuhui.com/kgb.jpg', 1500, '开放'),
('西安市水墨长安艺术博物馆', '西安市雁塔区雁塔路', '029-85568888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示长安画派作品和当代水墨艺术。', 'https://imgcdn.xianiuhui.com/smyb.jpg', 800, '开放'),
('曲江秦二世陵遗址公园博物馆', '西安市雁塔区曲江池路', '029-85578888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示秦二世皇帝陵遗址和秦朝历史。', 'https://imgcdn.xianiuhui.com/qehb.jpg', 1000, '开放'),
('中国杜陵秦砖汉瓦博物馆', '西安市雁塔区雁翔路', '029-85588888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示秦砖汉瓦等建筑构件文物。', 'https://imgcdn.xianiuhui.com/dlc.jpg', 600, '开放'),
('秦始皇帝陵铜车马博物馆', '西安市临潼区秦始皇陵内', '029-81399127', '与秦始皇帝陵博物院同步开放', '已含入秦始皇帝陵博物院门票', '展示铜车马等珍贵文物。', 'https://imgcdn.xianiuhui.com/cmc.jpg', 2000, '开放'),
('唐华清宫御汤遗址博物馆', '西安市临潼区华清路', '029-83812888', '旺季07:00-19:00，淡季08:00-18:00', '旺季218元/人，淡季168元/人', '展示唐代华清宫御汤遗址和皇家温泉文化。', 'https://imgcdn.xianiuhui.com/thqg.jpg', 3000, '开放'),
('西安关中民俗艺术博物院', '西安市长安区南五台山路', '029-85998888', '周二至周日 09:00-17:00，周一闭馆', '40元/人', '展示关中地区民俗文化和民间艺术。', 'https://imgcdn.xianiuhui.com/gzmzb.jpg', 1500, '开放'),
('鸿门宴博物馆', '西安市临潼区鸿门堡村', '029-83978888', '周二至周日 08:30-17:30，周一闭馆', '30元/人', '展示鸿门宴历史事件和楚汉相争文物。', 'https://imgcdn.xianiuhui.com/hmyb.jpg', 1000, '开放'),
('西安电子科技大学博物馆', '西安市雁塔区太白南路', '029-88208888', '周二至周五 09:00-17:00，周六周日闭馆', '免费', '展示电子科技发展历史和科普知识。', 'https://imgcdn.xianiuhui.com/dzkjb.jpg', 400, '开放'),
('中国古琴博物馆', '西安市雁塔区雁塔路', '029-85598888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示古琴艺术和珍贵古琴收藏。', 'https://imgcdn.xianiuhui.com/gqb.jpg', 500, '开放'),
('龙窝酒文化博物馆', '西安市莲湖区龙窝村', '029-88678888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示西安酒文化历史和传统酿酒工艺。', 'https://imgcdn.xianiuhui.com/lwhb.jpg', 400, '开放'),
('于右任书法艺术博物馆', '西安市雁塔区雁塔路', '029-85578888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示于右任先生书法艺术成就。', 'https://imgcdn.xianiuhui.com/yyrb.jpg', 500, '开放'),
('西安市大唐青铜镜博物馆', '西安市碑林区长安路', '029-85678888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示唐代青铜镜珍品。', 'https://imgcdn.xianiuhui.com/dtcjb.jpg', 400, '开放'),
('西安高陵钱币博物馆', '西安市高陵区南新街', '029-86918888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示历代钱币收藏和研究。', 'https://imgcdn.xianiuhui.com/glqbb.jpg', 400, '开放'),
('秦始皇帝陵文物陈列厅', '西安市临潼区秦始皇陵东侧', '029-81399127', '与秦始皇帝陵博物院同步开放', '已含入秦始皇帝陵博物院门票', '展示秦始皇陵出土文物精品。', 'https://imgcdn.xianiuhui.com/yclt.jpg', 2000, '开放'),
('西安交通大学(创新港校区)博物馆', '西安市西咸新区沣西新城', '029-88968888', '周二至周五 09:00-17:00，周六周日闭馆', '免费', '展示西安交通大学历史和科技成果。', 'https://imgcdn.xianiuhui.com/jdtxb.jpg', 500, '开放'),
('仙游寺博物馆', '西安市周至县仙游寺', '029-87158888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示仙游寺历史文化和佛教艺术。', 'https://imgcdn.xianiuhui.com/xyb.jpg', 500, '开放'),
('革命军烈博物馆', '西安市碑林区建国路', '029-87448888', '周二至周日 09:00-17:00，周一闭馆', '免费', '展示革命历史和军人烈士事迹。', 'https://imgcdn.xianiuhui.com/gmjlb.jpg', 400, '开放'),
('陕西钱币博物馆', '西安市碑林区南大街', '029-87238888', '周二至周日 09:00-17:00，周一闭馆（暂停开放）', '免费（需预约）', '展示历代钱币发展和珍贵收藏。', 'https://imgcdn.xianiuhui.com/sxqbb.jpg', 500, '暂停开放'),
('广仁德吉文博馆', '西安市新城区东新街', '029-87468888', '周二至周日 09:00-17:00，周一闭馆（暂停开放）', '免费（需预约）', '展示清代文物和艺术品。', 'https://imgcdn.xianiuhui.com/grdjb.jpg', 400, '暂停开放'),
('灰博物馆', '西安市雁塔区', '029-88888888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示当代艺术作品。', 'https://imgcdn.xianiuhui.com/huib.jpg', 500, '开放'),
('融创·曲江印·现代艺术中心', '西安市曲江新区', '029-88899999', '周二至周日 10:00-18:00，周一闭馆', '免费（需预约）', '展示现代艺术作品。', 'https://imgcdn.xianiuhui.com/rckj.jpg', 800, '开放'),
('西安青青草影视传媒有限公司创作基地', '西安市雁塔区雁塔路', '029-85598888', '周二至周日 09:00-17:00，周一闭馆', '免费（需预约）', '展示影视创作过程和成果。', 'https://imgcdn.xianiuhui.com/qqc.jpg', 300, '开放');

-- 插入模拟预约时段数据（未来7天的时段，不分时间段）
SET @start_date = CURDATE();

-- 生成未来7天的预约时段（每个博物馆每天1条记录）
INSERT INTO museum_schedules (museum_id, date, time_slot, capacity, remaining)
SELECT 
    museum_id,
    DATE_ADD(@start_date, INTERVAL day_offset DAY) AS date,
    '全天' AS time_slot,
    1000 AS capacity,
    1000 AS remaining
FROM (
    SELECT id AS museum_id FROM museums WHERE status = '开放'
) museums,
(
    SELECT 0 AS day_offset UNION ALL
    SELECT 1 AS day_offset UNION ALL
    SELECT 2 AS day_offset UNION ALL
    SELECT 3 AS day_offset UNION ALL
    SELECT 4 AS day_offset UNION ALL
    SELECT 5 AS day_offset UNION ALL
    SELECT 6 AS day_offset
) days
WHERE NOT (WEEKDAY(DATE_ADD(@start_date, INTERVAL day_offset DAY)) = 0); -- 周一闭馆日跳过所有博物馆

-- 插入模拟预约记录
INSERT INTO reservations (museum_id, schedule_id, name, phone, id_card, visitors, reservation_code, status) VALUES
(1, 1, '张三', '13800138000', '110101199001010001', 2, 'RES202604140001', '待核销'),
(1, 2, '李四', '13900139000', '110101199002020002', 1, 'RES202604140002', '待核销'),
(2, 8, '王五', '13700137000', '110101199003030003', 3, 'RES202604140003', '已核销'),
(3, 15, '赵六', '13600136000', '110101199004040004', 2, 'RES202604140004', '已取消'),
(4, 22, '孙七', '13500135000', '110101199005050005', 1, 'RES202604140005', '待核销');

-- 更新预约时段的剩余名额
UPDATE museum_schedules s
SET s.remaining = s.remaining - (
    SELECT COALESCE(SUM(r.visitors), 0)
    FROM reservations r
    WHERE r.schedule_id = s.id AND r.status = '待核销'
)
WHERE s.id IN (1, 2, 8, 15, 22);

-- 重新启用外键约束
SET FOREIGN_KEY_CHECKS = 1;
