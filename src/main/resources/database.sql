-- 智能社区服务平台数据库
CREATE DATABASE IF NOT EXISTS smart_community DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE smart_community;

-- 用户表
CREATE TABLE IF NOT EXISTS users
(
    id         INT PRIMARY KEY AUTO_INCREMENT,
    username   VARCHAR(50)                              NOT NULL UNIQUE COMMENT '用户名',
    password   VARCHAR(255)                             NOT NULL COMMENT '密码',
    real_name  VARCHAR(50) COMMENT '真实姓名',
    phone      VARCHAR(20) COMMENT '手机号',
    email      VARCHAR(100) COMMENT '邮箱',
    avatar     VARCHAR(255) COMMENT '头像',
    role       ENUM ('resident', 'property', 'service') NOT NULL DEFAULT 'resident' COMMENT '角色',
    id_card    VARCHAR(18) COMMENT '身份证号',
    verified   TINYINT(1)                                        DEFAULT 0 COMMENT '是否实名认证',
    status     TINYINT(1)                                        DEFAULT 1 COMMENT '状态 1-正常 0-禁用',
    created_at TIMESTAMP                                         DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP                                         DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_phone (phone),
    INDEX idx_role (role)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';

-- 报修表
CREATE TABLE IF NOT EXISTS repairs
(
    id           INT PRIMARY KEY AUTO_INCREMENT,
    user_id      INT          NOT NULL COMMENT '用户ID',
    title        VARCHAR(200) NOT NULL COMMENT '报修标题',
    description  TEXT COMMENT '报修描述',
    images       TEXT COMMENT '图片路径，多个用逗号分隔',
    category     VARCHAR(50) COMMENT '报修类别',
    location     VARCHAR(200) COMMENT '报修地点',
    status       ENUM ('pending', 'processing', 'completed', 'cancelled') DEFAULT 'pending' COMMENT '状态',
    handler_id   INT COMMENT '处理人ID',
    rating       INT COMMENT '评分 1-5',
    comment      TEXT COMMENT '评价',
    created_at   TIMESTAMP                                                DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP                                                DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    completed_at TIMESTAMP    NULL COMMENT '完成时间',
    FOREIGN KEY (user_id) REFERENCES users (id),
    FOREIGN KEY (handler_id) REFERENCES users (id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='报修表';

-- 物业费用表
CREATE TABLE IF NOT EXISTS property_fees
(
    id             INT PRIMARY KEY AUTO_INCREMENT,
    user_id        INT            NOT NULL COMMENT '用户ID',
    fee_type       VARCHAR(50)    NOT NULL COMMENT '费用类型',
    amount         DECIMAL(10, 2) NOT NULL COMMENT '金额',
    period VARCHAR (50) COMMENT '缴费周期',
    due_date       DATE COMMENT '到期日期',
    status         ENUM ('unpaid', 'paid', 'overdue') DEFAULT 'unpaid' COMMENT '状态',
    paid_at        TIMESTAMP      NULL COMMENT '支付时间',
    payment_method VARCHAR(50) COMMENT '支付方式',
    created_at     TIMESTAMP                          DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users (id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='物业费用表';

-- 停车位表
CREATE TABLE IF NOT EXISTS parking_spaces
(
    id           INT PRIMARY KEY AUTO_INCREMENT,
    space_number VARCHAR(20) NOT NULL UNIQUE COMMENT '车位号',
    user_id      INT COMMENT '用户ID',
    car_number   VARCHAR(20) COMMENT '车牌号',
    status       ENUM ('available', 'occupied', 'reserved') DEFAULT 'available' COMMENT '状态',
    monthly_fee  DECIMAL(10, 2) COMMENT '月租费用',
    start_date   DATE COMMENT '开始日期',
    end_date     DATE COMMENT '结束日期',
    created_at   TIMESTAMP                                  DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP                                  DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users (id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='停车位表';

-- 访客登记表
CREATE TABLE IF NOT EXISTS visitors
(
    id              INT PRIMARY KEY AUTO_INCREMENT,
    user_id         INT         NOT NULL COMMENT '被访用户ID',
    visitor_name    VARCHAR(50) NOT NULL COMMENT '访客姓名',
    visitor_phone   VARCHAR(20) NOT NULL COMMENT '访客电话',
    visitor_id_card VARCHAR(18) COMMENT '访客身份证',
    visit_reason    VARCHAR(200) COMMENT '来访事由',
    visit_date      TIMESTAMP   NOT NULL COMMENT '来访时间',
    leave_date      TIMESTAMP COMMENT '离开时间',
    status          ENUM ('pending', 'approved', 'rejected', 'completed') DEFAULT 'pending' COMMENT '状态',
    created_at      TIMESTAMP                                             DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users (id),
    INDEX idx_user_id (user_id),
    INDEX idx_visit_date (visit_date)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='访客登记表';

-- 邻里圈动态表
CREATE TABLE IF NOT EXISTS community_posts
(
    id             INT PRIMARY KEY AUTO_INCREMENT,
    user_id        INT  NOT NULL COMMENT '用户ID',
    content        TEXT NOT NULL COMMENT '内容',
    images         TEXT COMMENT '图片路径，多个用逗号分隔',
    likes          INT        DEFAULT 0 COMMENT '点赞数',
    comments_count INT        DEFAULT 0 COMMENT '评论数',
    status         TINYINT(1) DEFAULT 1 COMMENT '状态 1-正常 0-删除',
    created_at     TIMESTAMP  DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP  DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users (id),
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='邻里圈动态表';

-- 评论表
CREATE TABLE IF NOT EXISTS comments
(
    id         INT PRIMARY KEY AUTO_INCREMENT,
    post_id    INT  NOT NULL COMMENT '动态ID',
    user_id    INT  NOT NULL COMMENT '用户ID',
    content    TEXT NOT NULL COMMENT '评论内容',
    parent_id  INT COMMENT '父评论ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (post_id) REFERENCES community_posts (id),
    FOREIGN KEY (user_id) REFERENCES users (id),
    FOREIGN KEY (parent_id) REFERENCES comments (id),
    INDEX idx_post_id (post_id),
    INDEX idx_user_id (user_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='评论表';

-- 二手市场表
CREATE TABLE IF NOT EXISTS marketplace
(
    id          INT PRIMARY KEY AUTO_INCREMENT,
    user_id     INT            NOT NULL COMMENT '用户ID',
    title       VARCHAR(200)   NOT NULL COMMENT '标题',
    description TEXT COMMENT '描述',
    images      TEXT COMMENT '图片路径，多个用逗号分隔',
    price       DECIMAL(10, 2) NOT NULL COMMENT '价格',
    category    VARCHAR(50) COMMENT '分类',
    status      ENUM ('available', 'sold', 'removed') DEFAULT 'available' COMMENT '状态',
    views       INT                                   DEFAULT 0 COMMENT '浏览次数',
    created_at  TIMESTAMP                             DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP                             DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users (id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_category (category)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='二手市场表';

-- 技能交换表
CREATE TABLE IF NOT EXISTS skills
(
    id          INT PRIMARY KEY AUTO_INCREMENT,
    user_id     INT          NOT NULL COMMENT '用户ID',
    skill_name  VARCHAR(100) NOT NULL COMMENT '技能名称',
    description TEXT COMMENT '技能描述',
    category    VARCHAR(50) COMMENT '技能分类',
    price_type  ENUM ('free', 'paid', 'exchange') DEFAULT 'free' COMMENT '价格类型',
    price       DECIMAL(10, 2) COMMENT '价格',
    status      TINYINT(1)                        DEFAULT 1 COMMENT '状态 1-可用 0-不可用',
    created_at  TIMESTAMP                         DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users (id),
    INDEX idx_user_id (user_id),
    INDEX idx_category (category)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='技能交换表';

-- 失物招领表
CREATE TABLE IF NOT EXISTS lost_found
(
    id          INT PRIMARY KEY AUTO_INCREMENT,
    user_id     INT                    NOT NULL COMMENT '用户ID',
    type        ENUM ('lost', 'found') NOT NULL COMMENT '类型',
    title       VARCHAR(200)           NOT NULL COMMENT '标题',
    description TEXT COMMENT '描述',
    images      TEXT COMMENT '图片路径，多个用逗号分隔',
    location    VARCHAR(200) COMMENT '地点',
    contact     VARCHAR(100) COMMENT '联系方式',
    status      ENUM ('open', 'claimed', 'closed') DEFAULT 'open' COMMENT '状态',
    created_at  TIMESTAMP                          DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP                          DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users (id),
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_status (status)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='失物招领表';

-- 活动表
CREATE TABLE IF NOT EXISTS activities
(
    id                   INT PRIMARY KEY AUTO_INCREMENT,
    organizer_id         INT          NOT NULL COMMENT '组织者ID',
    title                VARCHAR(200) NOT NULL COMMENT '活动标题',
    description          TEXT COMMENT '活动描述',
    cover_image          VARCHAR(255) COMMENT '封面图片',
    location             VARCHAR(200) COMMENT '活动地点',
    start_time           TIMESTAMP    NOT NULL COMMENT '开始时间',
    end_time             TIMESTAMP    NOT NULL COMMENT '结束时间',
    max_participants     INT COMMENT '最大参与人数',
    current_participants INT                                                    DEFAULT 0 COMMENT '当前参与人数',
    status               ENUM ('upcoming', 'ongoing', 'completed', 'cancelled') DEFAULT 'upcoming' COMMENT '状态',
    created_at           TIMESTAMP                                              DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP                                              DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (organizer_id) REFERENCES users (id),
    INDEX idx_organizer_id (organizer_id),
    INDEX idx_status (status),
    INDEX idx_start_time (start_time)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='活动表';

-- 活动报名表
CREATE TABLE IF NOT EXISTS activity_registrations
(
    id            INT PRIMARY KEY AUTO_INCREMENT,
    activity_id   INT       NOT NULL COMMENT '活动ID',
    user_id       INT       NOT NULL COMMENT '用户ID',
    status        ENUM ('registered', 'checked_in', 'cancelled') DEFAULT 'registered' COMMENT '状态',
    check_in_time TIMESTAMP NULL COMMENT '签到时间',
    created_at    TIMESTAMP                                      DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (activity_id) REFERENCES activities (id),
    FOREIGN KEY (user_id) REFERENCES users (id),
    UNIQUE KEY uk_activity_user (activity_id, user_id),
    INDEX idx_activity_id (activity_id),
    INDEX idx_user_id (user_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='活动报名表';

-- 活动照片表
CREATE TABLE IF NOT EXISTS activity_photos
(
    id          INT PRIMARY KEY AUTO_INCREMENT,
    activity_id INT          NOT NULL COMMENT '活动ID',
    user_id     INT          NOT NULL COMMENT '上传用户ID',
    photo_url   VARCHAR(255) NOT NULL COMMENT '照片路径',
    description VARCHAR(500) COMMENT '照片描述',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (activity_id) REFERENCES activities (id),
    FOREIGN KEY (user_id) REFERENCES users (id),
    INDEX idx_activity_id (activity_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='活动照片表';

-- 通知表
CREATE TABLE IF NOT EXISTS notifications
(
    id         INT PRIMARY KEY AUTO_INCREMENT,
    user_id    INT COMMENT '用户ID，NULL表示全体通知',
    title      VARCHAR(200) NOT NULL COMMENT '通知标题',
    content    TEXT         NOT NULL COMMENT '通知内容',
    type       VARCHAR(50) COMMENT '通知类型',
    priority   ENUM ('low', 'normal', 'high', 'urgent') DEFAULT 'normal' COMMENT '优先级',
    is_read    TINYINT(1)                               DEFAULT 0 COMMENT '是否已读',
    created_at TIMESTAMP                                DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users (id),
    INDEX idx_user_id (user_id),
    INDEX idx_is_read (is_read),
    INDEX idx_created_at (created_at)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='通知表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS operation_logs
(
    id          INT PRIMARY KEY AUTO_INCREMENT,
    user_id     INT COMMENT '用户ID',
    operation   VARCHAR(100) NOT NULL COMMENT '操作类型',
    module      VARCHAR(50) COMMENT '模块',
    description TEXT COMMENT '操作描述',
    ip_address  VARCHAR(50) COMMENT 'IP地址',
    user_agent  VARCHAR(500) COMMENT '用户代理',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_operation (operation),
    INDEX idx_created_at (created_at)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='操作日志表';

-- 插入测试数据
INSERT INTO users (username, password, real_name, phone, email, role, verified)
VALUES ('admin', 'e10adc3949ba59abbe56e057f20f883e', '管理员', '13800138000', 'admin@community.com', 'property', 1),
       ('resident1', 'e10adc3949ba59abbe56e057f20f883e', '张三', '13800138001', 'zhangsan@example.com', 'resident', 1),
       ('resident2', 'e10adc3949ba59abbe56e057f20f883e', '李四', '13800138002', 'lisi@example.com', 'resident', 1),
       ('service1', 'e10adc3949ba59abbe56e057f20f883e', '维修师傅', '13800138003', 'service@example.com', 'service', 1);

-- 智能社区服务平台测试数据

-- 为用户表添加更多测试用户
INSERT INTO users (username, password, real_name, phone, email, avatar, role, id_card, verified, status)
VALUES ('resident3', 'e10adc3949ba59abbe56e057f20f883e', '王五', '13800138004', 'wangwu@example.com', NULL, 'resident',
        '11010119900307XXXX', 1, 1),
       ('resident4', 'e10adc3949ba59abbe56e057f20f883e', '赵六', '13800138005', 'zhaoliu@example.com', NULL, 'resident',
        '11010119910408XXXX', 1, 1),
       ('property_manager', 'e10adc3949ba59abbe56e057f20f883e', '物业经理', '13800138006', 'manager@community.com',
        NULL, 'property', '11010119850509XXXX', 1, 1),
       ('service2', 'e10adc3949ba59abbe56e057f20f883e', '水电工', '13800138007', 'electrician@example.com', NULL,
        'service', '11010119880610XXXX', 1, 1),
       ('service3', 'e10adc3949ba59abbe56e057f20f883e', '清洁员', '13800138008', 'cleaner@example.com', NULL, 'service',
        '11010119900711XXXX', 1, 1);

-- 报修表测试数据
INSERT INTO repairs (user_id, title, description, images, category, location, status, handler_id, rating, comment,
                     created_at, completed_at)
VALUES (2, '水管漏水', '卫生间水管漏水，需要紧急修理', '/uploads/images/repair1.jpg', 'plumbing', '1栋101室',
        'completed', 8, 4, '修理及时，服务态度好', NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 1 DAY),
       (3, '门锁损坏', '入户门锁无法正常使用', '/uploads/images/repair2.jpg', 'security', '2栋202室', 'processing', 8,
        NULL, NULL, NOW() - INTERVAL 1 DAY, NULL),
       (2, '墙面开裂', '客厅墙面出现裂缝', '/uploads/images/repair3.jpg,/uploads/images/repair4.jpg', 'renovation',
        '1栋101室', 'pending', NULL, NULL, NULL, NOW(), NULL),
       (4, '空调不制冷', '卧室空调制冷效果差', '/uploads/images/repair5.jpg', 'appliance', '3栋303室', 'completed', 7,
        5, '师傅技术很好，问题解决了', NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 2 DAY);

-- 物业费用表测试数据
INSERT INTO property_fees (user_id, fee_type, amount, period, due_date, status, paid_at, payment_method)
VALUES (2, '物业管理费', 300.00, '2023年10月', '2023-10-31', 'paid', NOW() - INTERVAL 5 DAY, '微信支付'),
       (2, '物业管理费', 300.00, '2023年11月', '2023-11-30', 'unpaid', NULL, NULL),
       (3, '物业管理费', 350.00, '2023年10月', '2023-10-31', 'paid', NOW() - INTERVAL 3 DAY, '支付宝'),
       (3, '物业管理费', 350.00, '2023年11月', '2023-11-30', 'unpaid', NULL, NULL),
       (4, '物业管理费', 400.00, '2023年10月', '2023-10-31', 'overdue', NULL, NULL),
       (4, '物业管理费', 400.00, '2023年11月', '2023-11-30', 'unpaid', NULL, NULL);

-- 停车位表测试数据
INSERT INTO parking_spaces (space_number, user_id, car_number, status, monthly_fee, start_date, end_date)
VALUES ('A001', 2, '京A12345', 'occupied', 200.00, '2023-01-01', '2023-12-31'),
       ('A002', 3, '京B67890', 'occupied', 200.00, '2023-01-01', '2023-12-31'),
       ('A003', NULL, NULL, 'available', 200.00, NULL, NULL),
       ('A004', 4, '京C11111', 'occupied', 200.00, '2023-06-01', '2024-05-31'),
       ('B001', NULL, NULL, 'reserved', 150.00, '2023-11-15', '2023-11-20');

-- 访客登记表测试数据
INSERT INTO visitors (user_id, visitor_name, visitor_phone, visitor_id_card, visit_reason, visit_date, leave_date,
                      status)
VALUES (2, '李明', '13900112233', '11010119850101XXXX', '朋友来访', NOW() - INTERVAL 1 HOUR, NOW(), 'completed'),
       (3, '快递员张三', '13911223344', '11010119800202XXXX', '送快递', NOW() - INTERVAL 30 MINUTE, NULL, 'pending'),
       (2, '装修工人', '13922334455', '11010119750303XXXX', '上门装修', NOW() + INTERVAL 2 HOUR, NULL, 'approved'),
       (4, '家政服务', '13933445566', '11010119820404XXXX', '家政服务', NOW() + INTERVAL 1 DAY, NULL, 'pending');

-- 邻里圈动态表测试数据
INSERT INTO community_posts (user_id, content, images, likes, comments_count, status)
VALUES (2, '今天天气真好，小区里的花都开了！', '/uploads/images/post1.jpg,/uploads/images/post2.jpg', 5, 2, 1),
       (3, '求推荐附近的早餐店，谢谢大家！', NULL, 2, 3, 1),
       (4, '新买了几盆绿植，大家看看怎么样？', '/uploads/images/post3.jpg', 8, 1, 1),
       (5, '社区活动中心开放了，环境很不错！',
        '/uploads/images/post4.jpg,/uploads/images/post5.jpg,/uploads/images/post6.jpg', 12, 4, 1),
       (2, '有人丢钥匙吗？在楼下捡到一串', NULL, 3, 5, 1);

-- 评论表测试数据
INSERT INTO comments (post_id, user_id, content, parent_id)
VALUES (1, 3, '确实很漂亮，春天来了', NULL),
       (1, 4, '在哪里拍的？我也想去看看', NULL),
       (2, 2, '推荐楼下的早餐铺，味道不错', NULL),
       (2, 5, '我家附近有家包子铺很好吃', NULL),
       (2, 3, '谢谢推荐！', 5),
       (3, 2, '很漂亮！', NULL),
       (4, 2, '看起来很棒，下次去体验一下', NULL),
       (4, 3, '是的，设施很齐全', NULL),
       (4, 5, '有瑜伽课吗？', NULL),
       (5, 4, '是我丢的，谢谢！', NULL),
       (5, 2, '已经联系上了', 10);

-- 二手市场表测试数据
INSERT INTO marketplace (user_id, title, description, images, price, category, status, views)
VALUES (2, '儿童自行车', '九成新儿童自行车，孩子长大了用不上了', '/uploads/images/market1.jpg', 150.00, 'children',
        'available', 25),
       (3, '小米手机', '小米10，6+128G，正常使用，换新机出售', '/uploads/images/market2.jpg,/uploads/images/market3.jpg',
        1200.00, 'electronics', 'sold', 42),
       (4, '沙发', '布艺沙发，买来没多久，搬家出售',
        '/uploads/images/market4.jpg,/uploads/images/market5.jpg,/uploads/images/market6.jpg', 800.00, 'furniture',
        'available', 18),
       (2, '书籍转让', '育儿书籍，全新未拆封', '/uploads/images/market7.jpg', 80.00, 'books', 'available', 12),
       (5, '跑步机', '家用跑步机，基本没怎么用过', '/uploads/images/market8.jpg', 1500.00, 'sports', 'available', 30);

-- 技能交换表测试数据
INSERT INTO skills (user_id, skill_name, description, category, price_type, price, status)
VALUES (2, '英语辅导', '大学英语老师，可辅导中小学生英语', 'education', 'paid', 100.00, 1),
       (3, '吉他教学', '专业吉他手，5年教学经验', 'music', 'paid', 150.00, 1),
       (4, '烹饪技巧', '擅长川菜和家常菜制作', 'cooking', 'free', 0.00, 1),
       (5, '编程入门', '软件工程师，可教授Python基础', 'technology', 'exchange', 0.00, 1),
       (2, '摄影服务', '业余摄影师，承接活动拍摄', 'photography', 'paid', 300.00, 1);

-- 失物招领表测试数据
INSERT INTO lost_found (user_id, type, title, description, images, location, contact, status)
VALUES (2, 'found', '钱包一个', '黑色钱包，内有身份证和银行卡', '/uploads/images/lf1.jpg', '小区门口', '13800138001',
        'claimed'),
       (3, 'lost', '钥匙一串', '车钥匙和家门钥匙', NULL, '公园附近', '13800138002', 'open'),
       (4, 'found', '儿童玩具', '小熊玩偶，毛绒玩具', '/uploads/images/lf2.jpg', '儿童游乐区', '13800138003', 'open'),
       (2, 'lost', '雨伞', '黑色折叠伞，昨天丢失', NULL, '1栋楼下', '13800138001', 'closed'),
       (5, 'found', '眼镜一副', '黑色框架眼镜', '/uploads/images/lf3.jpg', '图书馆', '13800138008', 'open');

-- 活动表测试数据
INSERT INTO activities (organizer_id, title, description, cover_image, location, start_time, end_time, max_participants,
                        current_participants, status)
VALUES (6, '社区健康讲座', '邀请专家讲解老年人健康保健知识', '/uploads/images/activity1.jpg', '社区活动中心',
        NOW() + INTERVAL 2 DAY, NOW() + INTERVAL 2 DAY + INTERVAL 2 HOUR, 50, 23, 'upcoming'),
       (2, '亲子运动会', '增进家长与孩子感情的趣味运动项目', '/uploads/images/activity2.jpg', '小区广场',
        NOW() - INTERVAL 1 DAY, NOW() - INTERVAL 1 DAY + INTERVAL 3 HOUR, 30, 30, 'completed'),
       (3, '跳蚤市场', '闲置物品交换，环保又实用', '/uploads/images/activity3.jpg', '小区中庭', NOW() + INTERVAL 1 WEEK,
        NOW() + INTERVAL 1 WEEK + INTERVAL 4 HOUR, 100, 12, 'upcoming'),
       (7, '消防安全演练', '学习消防知识，提高安全意识', '/uploads/images/activity4.jpg', '小区空地',
        NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY + INTERVAL 1 HOUR, 80, 45, 'completed');

-- 活动报名表测试数据
INSERT INTO activity_registrations (activity_id, user_id, status, check_in_time)
VALUES (1, 2, 'registered', NULL),
       (1, 3, 'registered', NULL),
       (1, 4, 'registered', NULL),
       (2, 2, 'checked_in', NOW() - INTERVAL 1 DAY + INTERVAL 9 HOUR),
       (2, 3, 'checked_in', NOW() - INTERVAL 1 DAY + INTERVAL 9 HOUR + INTERVAL 5 MINUTE),
       (2, 5, 'registered', NULL),
       (3, 2, 'registered', NULL),
       (3, 4, 'registered', NULL);

-- 活动照片表测试数据
INSERT INTO activity_photos (activity_id, user_id, photo_url, description)
VALUES (2, 2, '/uploads/images/act_photo1.jpg', '亲子游戏环节'),
       (2, 3, '/uploads/images/act_photo2.jpg', '颁奖仪式'),
       (2, 2, '/uploads/images/act_photo3.jpg', '集体合影'),
       (4, 7, '/uploads/images/act_photo4.jpg', '消防演练现场'),
       (4, 7, '/uploads/images/act_photo5.jpg', '灭火器使用演示');

-- 通知表测试数据
INSERT INTO notifications (user_id, title, content, type, priority, is_read)
VALUES (NULL, '国庆节放假通知', '国庆节期间物业服务中心放假安排，请合理安排时间办理业务', 'general', 'normal', 0),
       (2, '物业费缴纳提醒', '您的11月份物业费即将到期，请及时缴纳', 'payment', 'normal', 1),
       (3, '车辆停放通知', '因施工需要，B区停车场临时关闭，请将车辆停放到A区', 'parking', 'high', 0),
       (4, '维修进度更新', '您提交的空调维修申请正在处理中，预计明天完成', 'repair', 'normal', 1),
       (NULL, '社区安全提醒', '近期有陌生人进入小区，请注意防范，发现可疑人员及时联系物业', 'security', 'high', 0),
       (2, '邻里圈互动提醒', '您发布的帖子有新的评论', 'community', 'low', 0);

-- 操作日志表测试数据
INSERT INTO operation_logs (user_id, operation, module, description, ip_address, user_agent)
VALUES (2, 'login', 'auth', '用户登录系统', '192.168.1.100', 'Mozilla/5.0...'),
       (2, 'create_post', 'community', '发布邻里圈动态', '192.168.1.100', 'Mozilla/5.0...'),
       (3, 'submit_repair', 'repairs', '提交报修申请', '192.168.1.101', 'Mozilla/5.0...'),
       (6, 'view_reports', 'admin', '查看系统报表', '192.168.1.50', 'Mozilla/5.0...'),
       (2, 'update_profile', 'profile', '更新个人资料', '192.168.1.100', 'Mozilla/5.0...'),
       (4, 'register_activity', 'activities', '报名参加活动', '192.168.1.102', 'Mozilla/5.0...'),
       (7, 'update_repair_status', 'repairs', '更新报修单状态', '192.168.1.51', 'Mozilla/5.0...');
