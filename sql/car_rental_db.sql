-- ============================================================
-- 汽车租赁管理系统 数据库脚本
-- 数据库：car_rental_db    字符集：utf8mb4
-- 包含 7 张表：用户表、轮播图表、车型分类表、车辆表、租赁订单表、评价表、操作日志表
-- ============================================================

DROP DATABASE IF EXISTS car_rental_db;
CREATE DATABASE car_rental_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE car_rental_db;

-- ------------------------------------------------------------
-- 1. 用户表
-- ------------------------------------------------------------
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL COMMENT '登录密码（BCrypt加密）',
    nickname    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    email       VARCHAR(50)  DEFAULT NULL COMMENT '邮箱',
    id_card     VARCHAR(30)  DEFAULT NULL COMMENT '身份证号',
    avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
    role        VARCHAR(20)  NOT NULL DEFAULT 'user' COMMENT '角色：user普通用户 / admin管理员',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1正常 0禁用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';

-- ------------------------------------------------------------
-- 2. 轮播图表
-- ------------------------------------------------------------
CREATE TABLE banner (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '轮播图ID',
    title       VARCHAR(100) NOT NULL COMMENT '标题',
    image_url   VARCHAR(255) NOT NULL COMMENT '图片地址',
    link_url    VARCHAR(255) DEFAULT NULL COMMENT '跳转地址',
    sort        INT          NOT NULL DEFAULT 0 COMMENT '排序号（越小越靠前）',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1显示 0隐藏',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='轮播图表';

-- ------------------------------------------------------------
-- 3. 车型分类表
-- ------------------------------------------------------------
CREATE TABLE car_category (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    name        VARCHAR(50) NOT NULL COMMENT '分类名称',
    icon        VARCHAR(50) DEFAULT NULL COMMENT '分类图标',
    sort        INT         NOT NULL DEFAULT 0 COMMENT '排序号',
    status      TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='车型分类表';

-- ------------------------------------------------------------
-- 4. 车辆表
-- ------------------------------------------------------------
CREATE TABLE car (
    id           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '车辆ID',
    category_id  BIGINT        NOT NULL COMMENT '车型分类ID',
    car_name     VARCHAR(100)  NOT NULL COMMENT '车辆名称',
    brand        VARCHAR(50)   NOT NULL COMMENT '品牌',
    model        VARCHAR(50)   DEFAULT NULL COMMENT '车型年款',
    plate_number VARCHAR(20)   NOT NULL COMMENT '车牌号',
    cover_image  VARCHAR(255)  DEFAULT NULL COMMENT '车辆图片',
    seats        INT           NOT NULL DEFAULT 5 COMMENT '座位数',
    gearbox      VARCHAR(20)   NOT NULL DEFAULT '自动' COMMENT '变速箱：自动/手动',
    fuel_type    VARCHAR(20)   NOT NULL DEFAULT '汽油' COMMENT '能源类型：汽油/柴油/纯电/混动',
    daily_price  DECIMAL(10,2) NOT NULL COMMENT '日租金（元/天）',
    deposit      DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '押金（元）',
    status       TINYINT       NOT NULL DEFAULT 1 COMMENT '状态：1可租 2已预定 3租赁中 4维护中',
    mileage      DECIMAL(10,1) NOT NULL DEFAULT 0 COMMENT '行驶里程（万公里）',
    description  VARCHAR(500)  DEFAULT NULL COMMENT '车辆描述',
    rent_count   INT           NOT NULL DEFAULT 0 COMMENT '累计租赁次数',
    create_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_plate_number (plate_number),
    KEY idx_category (category_id),
    KEY idx_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='车辆表';

-- ------------------------------------------------------------
-- 5. 车辆图集表
-- ------------------------------------------------------------
CREATE TABLE car_image (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '图片ID',
    car_id      BIGINT       NOT NULL COMMENT '车辆ID',
    image_url   VARCHAR(255) NOT NULL COMMENT '图片地址',
    sort        INT          NOT NULL DEFAULT 1 COMMENT '展示顺序',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_car (car_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='车辆图集表';

-- ------------------------------------------------------------
-- 6. 租赁订单表
-- ------------------------------------------------------------
CREATE TABLE rental_order (
    id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    order_no      VARCHAR(32)   NOT NULL COMMENT '订单编号',
    user_id       BIGINT        NOT NULL COMMENT '下单用户ID',
    car_id        BIGINT        NOT NULL COMMENT '车辆ID',
    start_date    DATE          NOT NULL COMMENT '取车日期',
    end_date      DATE          NOT NULL COMMENT '还车日期',
    days          INT           NOT NULL COMMENT '租赁天数',
    daily_price   DECIMAL(10,2) NOT NULL COMMENT '日租金',
    deposit       DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '押金',
    total_amount  DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    contact_name  VARCHAR(50)   NOT NULL COMMENT '联系人',
    contact_phone VARCHAR(20)   NOT NULL COMMENT '联系电话',
    status        TINYINT       NOT NULL DEFAULT 0 COMMENT '状态：0待支付 1待取车 2租赁中 3已完成 4已取消',
    remark        VARCHAR(255)  DEFAULT NULL COMMENT '备注',
    create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    update_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user (user_id),
    KEY idx_car (car_id),
    KEY idx_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='租赁订单表';

-- ------------------------------------------------------------
-- 7. 评价表
-- ------------------------------------------------------------
CREATE TABLE review (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '评价ID',
    order_id    BIGINT       NOT NULL COMMENT '订单ID',
    user_id     BIGINT       NOT NULL COMMENT '评价用户ID',
    car_id      BIGINT       NOT NULL COMMENT '车辆ID',
    rating      TINYINT      NOT NULL DEFAULT 5 COMMENT '评分（1-5星）',
    content     VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order (order_id),
    KEY idx_car (car_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='评价表';

-- ------------------------------------------------------------
-- 8. 操作日志表（AOP 切面自动写入）
-- ------------------------------------------------------------
CREATE TABLE operation_log (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    user_id        BIGINT       DEFAULT NULL COMMENT '操作人ID',
    username       VARCHAR(50)  DEFAULT NULL COMMENT '操作人账号',
    module         VARCHAR(50)  DEFAULT NULL COMMENT '所属模块',
    operation      VARCHAR(100) DEFAULT NULL COMMENT '操作说明',
    request_method VARCHAR(10)  DEFAULT NULL COMMENT '请求方式',
    params         VARCHAR(1000) DEFAULT NULL COMMENT '请求参数',
    ip             VARCHAR(50)  DEFAULT NULL COMMENT '客户端IP',
    cost_time      BIGINT       DEFAULT NULL COMMENT '耗时（毫秒）',
    success        TINYINT      NOT NULL DEFAULT 1 COMMENT '是否成功：1成功 0失败',
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='操作日志表';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 用户（密码均为 123456，BCrypt 加密存储）
INSERT INTO sys_user (id, username, password, nickname, phone, email, id_card, role, status) VALUES
(1, 'admin', '$2a$10$Ku3Zf4rx.cZsw6wB0VP/RuAUjnean22AOCTKfkMhFrKXolXsqKXSO', '系统管理员', '13800000000', 'admin@rentcar.com', '110101199001010011', 'admin', 1),
(2, 'zhangsan', '$2a$10$Ku3Zf4rx.cZsw6wB0VP/RuAUjnean22AOCTKfkMhFrKXolXsqKXSO', '张三', '13812345678', 'zhangsan@163.com', '440301199805204521', 'user', 1),
(3, 'lisi', '$2a$10$Ku3Zf4rx.cZsw6wB0VP/RuAUjnean22AOCTKfkMhFrKXolXsqKXSO', '李四', '13998765432', 'lisi@qq.com', '440301199911083316', 'user', 1);

-- 轮播图
INSERT INTO banner (id, title, image_url, link_url, sort, status) VALUES
(1, '新车上市 低至 8 折', '/img/banners/banner1.jpg', '/cars.html', 1, 1),
(2, '新能源专场 免押金租车', '/img/banners/banner2.jpg', '/cars.html?categoryId=4', 2, 1),
(3, '商务出行 GL8 特惠', '/img/banners/banner3.jpg', '/cars.html?categoryId=3', 3, 1);

-- 车型分类
INSERT INTO car_category (id, name, icon, sort, status) VALUES
(1, '轿车', '🚗', 1, 1),
(2, 'SUV', '🚙', 2, 1),
(3, '商务MPV', '🚐', 3, 1),
(4, '新能源', '⚡', 4, 1),
(5, '跑车', '🏎', 5, 1);

-- 车辆
INSERT INTO car (id, category_id, car_name, brand, model, plate_number, cover_image, seats, gearbox, fuel_type, daily_price, deposit, status, mileage, description, rent_count) VALUES
(1, 1, '大众朗逸 2023款', '大众', '朗逸 280TSI', '粤B·A12345', '/img/cars/car1.jpg', 5, '自动', '汽油', 180.00, 2000.00, 1, 2.6, '经济实惠的家用轿车，油耗低，适合城市通勤与短途出行。', 26),
(2, 2, '本田CR-V 2023款', '本田', 'CR-V 240TURBO', '粤B·B23456', '/img/cars/car2.jpg', 5, '自动', '汽油', 280.00, 3000.00, 1, 3.1, '空间宽敞的紧凑型SUV，动力充沛，适合家庭长途自驾。', 19),
(3, 3, '别克GL8 商务版', '别克', 'GL8 陆上公务舱', '粤B·C34567', '/img/cars/car3.jpg', 7, '自动', '汽油', 450.00, 5000.00, 1, 5.4, '7座商务MPV，二排航空座椅，商务接待首选。', 12),
(4, 4, '特斯拉 Model 3', '特斯拉', 'Model 3 后驱版', '粤B·D45678', '/img/cars/car4.jpg', 5, '自动', '纯电', 380.00, 4000.00, 1, 1.8, '纯电动轿跑，智能辅助驾驶，续航 556km。', 33),
(5, 4, '比亚迪 汉EV', '比亚迪', '汉EV 冠军版', '粤B·E56789', '/img/cars/car5.jpg', 5, '自动', '纯电', 320.00, 3500.00, 1, 2.2, '国产新能源旗舰轿车，刀片电池，安全舒适。', 21),
(6, 1, '丰田凯美瑞 2022款', '丰田', '凯美瑞 2.0G', '粤B·F67890', '/img/cars/car6.jpg', 5, '自动', '混动', 260.00, 3000.00, 1, 4.5, '油电混动中型轿车，安静平顺，保值率高。', 15),
(7, 5, '宝马 430i 敞篷', '宝马', '430i Convertible', '粤B·G78901', '/img/cars/car7.jpg', 4, '自动', '汽油', 680.00, 8000.00, 1, 1.2, '敞篷跑车，2.0T 高功率发动机，驾驶乐趣十足。', 6),
(8, 2, '理想 L7', '理想', 'L7 Pro', '粤B·H89012', '/img/cars/car8.jpg', 5, '自动', '混动', 520.00, 6000.00, 1, 0.9, '增程式大五座SUV，冰箱彩电大沙发，家用舒适之选。', 9);

-- 车辆图集（每辆车 3 张：封面 + 2 张补充实拍）
INSERT INTO car_image (id, car_id, image_url, sort) VALUES
(1, 1, '/img/cars/car1.jpg', 1), (2, 1, '/img/cars/car1_2.jpg', 2), (3, 1, '/img/cars/car1_3.jpg', 3),
(4, 2, '/img/cars/car2.jpg', 1), (5, 2, '/img/cars/car2_2.jpg', 2), (6, 2, '/img/cars/car2_3.jpg', 3),
(7, 3, '/img/cars/car3.jpg', 1), (8, 3, '/img/cars/car3_2.jpg', 2), (9, 3, '/img/cars/car3_3.jpg', 3),
(10, 4, '/img/cars/car4.jpg', 1), (11, 4, '/img/cars/car4_2.jpg', 2), (12, 4, '/img/cars/car4_3.jpg', 3),
(13, 5, '/img/cars/car5.jpg', 1), (14, 5, '/img/cars/car5_2.jpg', 2), (15, 5, '/img/cars/car5_3.jpg', 3),
(16, 6, '/img/cars/car6.jpg', 1), (17, 6, '/img/cars/car6_2.jpg', 2), (18, 6, '/img/cars/car6_3.jpg', 3),
(19, 7, '/img/cars/car7.jpg', 1), (20, 7, '/img/cars/car7_2.jpg', 2), (21, 7, '/img/cars/car7_3.jpg', 3),
(22, 8, '/img/cars/car8.jpg', 1), (23, 8, '/img/cars/car8_2.jpg', 2), (24, 8, '/img/cars/car8_3.jpg', 3);

-- 租赁订单
INSERT INTO rental_order (id, order_no, user_id, car_id, start_date, end_date, days, daily_price, deposit, total_amount, contact_name, contact_phone, status, remark, create_time) VALUES
(1, 'RC20261120093012001', 2, 4, '2026-11-25', '2026-11-27', 2, 380.00, 4000.00, 760.00, '张三', '13812345678', 3, '需要满电交付', '2026-11-20 09:30:12'),
(2, 'RC20261201081533002', 2, 2, '2026-12-15', '2026-12-17', 2, 280.00, 3000.00, 560.00, '张三', '13812345678', 1, '', '2026-12-01 08:15:33'),
(3, 'RC20261205164005003', 3, 5, '2026-12-20', '2026-12-21', 1, 320.00, 3500.00, 320.00, '李四', '13998765432', 0, '', NOW() - INTERVAL 4 MINUTE),
(4, 'RC20261118102045004', 3, 2, '2026-11-20', '2026-11-25', 5, 280.00, 3000.00, 1400.00, '李四', '13998765432', 3, '', '2026-11-18 10:20:45');

-- 评价
INSERT INTO review (id, order_id, user_id, car_id, rating, content, create_time) VALUES
(1, 1, 2, 4, 5, '车况非常好，交付时满电，驾驶体验很棒，下次还选这家！', '2026-11-27 18:20:00'),
(2, 4, 3, 2, 4, '空间大，动力足，就是取车排队等了一会儿。', '2026-11-25 19:10:00');
