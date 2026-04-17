-- 创建数据库
CREATE DATABASE IF NOT EXISTS travel_xian CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE travel_xian;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    created_at DATETIME NOT NULL
);

-- 社区帖子表
CREATE TABLE IF NOT EXISTS community_posts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    author VARCHAR(50) NOT NULL,
    created_at DATETIME NOT NULL,
    likes INT DEFAULT 0,
    comments INT DEFAULT 0,
    collections INT DEFAULT 0,
    image VARCHAR(500)
);

-- 评论表
CREATE TABLE IF NOT EXISTS comments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    post_id BIGINT NOT NULL,
    author VARCHAR(50) NOT NULL,
    content TEXT NOT NULL,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (post_id) REFERENCES community_posts(id) ON DELETE CASCADE
);

-- 收藏表
CREATE TABLE IF NOT EXISTS collections (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    post_id BIGINT NOT NULL,
    username VARCHAR(50) NOT NULL,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (post_id) REFERENCES community_posts(id) ON DELETE CASCADE,
    UNIQUE KEY (post_id, username)
);

-- 点赞表
CREATE TABLE IF NOT EXISTS likes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    post_id BIGINT NOT NULL,
    username VARCHAR(50) NOT NULL,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (post_id) REFERENCES community_posts(id) ON DELETE CASCADE,
    UNIQUE KEY (post_id, username)
);

-- 插入初始数据
INSERT INTO community_posts (title, content, author, created_at, likes, comments, collections, image) VALUES
('大雁塔的夜景真美', '晚上去了大雁塔，夜景非常漂亮，音乐喷泉也很壮观。推荐大家傍晚时分去游览。', '游客小明', NOW() - INTERVAL 3 DAY, 45, 12, 8, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Giant Wild Goose Pagoda night view, music fountain, colorful lights, tourists, beautiful scene&image_size=landscape_16_9'),
('兵马俑一日游攻略', '今天去了兵马俑，人很多但很值得。建议早上早点去，避开人流高峰。讲解服务很专业，推荐购买。', '旅行爱好者', NOW() - INTERVAL 5 DAY, 89, 23, 15, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Terracotta Army, ancient Chinese soldiers, museum, tourists visiting, historical site&image_size=landscape_16_9'),
('西安美食推荐', '尝试了肉夹馍、凉皮、羊肉泡馍，都非常好吃。推荐去回民街，但要注意选择口碑好的店铺。', '美食达人', NOW() - INTERVAL 7 DAY, 123, 34, 22, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Xian food, roujiamo (meat sandwich), liangpi (cold noodles), yangrou paomo (lamb soup), traditional Chinese dishes&image_size=landscape_16_9'),
('明城墙骑行体验', '租了一辆自行车在明城墙上骑行，风景非常好，可以看到整个西安城的景色。建议在下午四点左右去，太阳不那么晒。', '自行车爱好者', NOW() - INTERVAL 10 DAY, 67, 18, 10, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Xian City Wall, ancient fortification, people cycling, panoramic view, traditional Chinese architecture&image_size=landscape_16_9'),
('华清宫的历史韵味', '参观了华清宫，了解了唐玄宗和杨贵妃的故事。景区环境优美，历史文化底蕴深厚，值得一去。', '历史爱好者', NOW() - INTERVAL 12 DAY, 54, 15, 9, 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Huaqing Palace, Tang Dynasty royal garden, hot springs, historical site, beautiful scenery&image_size=landscape_16_9');