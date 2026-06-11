-- 添加最后人流量时间字段
-- 用于记录景区最后一次成功获取人流量数据的时间
-- 如果超过30天无人流量数据，则自动删除该景区

ALTER TABLE all_attractions 
ADD COLUMN last_traffic_time DATETIME NULL COMMENT '最后一次获取人流量数据的时间';

-- 为现有景区设置初始值（使用当前时间，假设都是活跃的）
UPDATE all_attractions SET last_traffic_time = NOW() WHERE last_traffic_time IS NULL;