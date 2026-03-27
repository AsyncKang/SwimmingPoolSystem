-- ============================================
-- 游泳馆票务与泳客管理系统数据库
-- 数据库版本：v2.0
-- 生成时间：2024
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS swimming_pool DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE swimming_pool;

-- ============================================
-- 1. 票务类型表
-- ============================================
CREATE TABLE IF NOT EXISTS ticket_type (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    type_name VARCHAR(50) NOT NULL COMMENT '票务类型名称（单次票、次卡、月卡、年卡）',
    price DECIMAL(10,2) NOT NULL COMMENT '价格',
    duration_days INT COMMENT '有效期天数（次卡、月卡、年卡）',
    times INT COMMENT '可用次数（次卡）',
    description TEXT COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_type_name (type_name),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='票务类型表';

-- ============================================
-- 2. 促销活动表
-- ============================================
CREATE TABLE IF NOT EXISTS promotion (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    promotion_name VARCHAR(100) NOT NULL COMMENT '促销活动名称',
    ticket_type_id BIGINT COMMENT '关联票务类型ID（NULL表示所有类型）',
    discount_type TINYINT NOT NULL COMMENT '折扣类型：1-固定金额，2-百分比',
    discount_value DECIMAL(10,2) NOT NULL COMMENT '折扣值',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_ticket_type_id (ticket_type_id),
    INDEX idx_start_end_time (start_time, end_time),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='促销活动表';

-- ============================================
-- 3. 会员表
-- ============================================
CREATE TABLE IF NOT EXISTS member (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    member_no VARCHAR(50) UNIQUE NOT NULL COMMENT '会员编号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    gender TINYINT COMMENT '性别：1-男，2-女',
    birthday DATE COMMENT '生日',
    id_card VARCHAR(18) COMMENT '身份证号',
    address VARCHAR(200) COMMENT '地址',
    member_level TINYINT DEFAULT 1 COMMENT '会员等级：1-普通，2-银卡，3-金卡，4-钻石',
    points INT DEFAULT 0 COMMENT '积分',
    total_consumption DECIMAL(10,2) DEFAULT 0.00 COMMENT '累计消费',
    status TINYINT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_member_no (member_no),
    INDEX idx_phone (phone),
    INDEX idx_member_level (member_level),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员表';

-- ============================================
-- 4. 会员卡表（会员购买的票务）
-- ============================================
CREATE TABLE IF NOT EXISTS member_card (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    ticket_type_id BIGINT NOT NULL COMMENT '票务类型ID',
    card_no VARCHAR(50) UNIQUE NOT NULL COMMENT '卡号',
    total_times INT COMMENT '总次数（次卡）',
    remaining_times INT COMMENT '剩余次数（次卡）',
    start_date DATE COMMENT '开始日期',
    end_date DATE COMMENT '结束日期',
    status TINYINT DEFAULT 1 COMMENT '状态：1-有效，2-已用完，3-已过期，0-已退卡',
    purchase_price DECIMAL(10,2) NOT NULL COMMENT '购买价格',
    purchase_time DATETIME NOT NULL COMMENT '购买时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_member_id (member_id),
    INDEX idx_ticket_type_id (ticket_type_id),
    INDEX idx_card_no (card_no),
    INDEX idx_status (status),
    INDEX idx_end_date (end_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员卡表';

-- ============================================
-- 5. 票务销售记录表
-- ============================================
CREATE TABLE IF NOT EXISTS ticket_sale (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    sale_no VARCHAR(50) UNIQUE NOT NULL COMMENT '销售单号',
    member_id BIGINT COMMENT '会员ID（NULL表示非会员购买）',
    ticket_type_id BIGINT NOT NULL COMMENT '票务类型ID',
    quantity INT NOT NULL DEFAULT 1 COMMENT '数量',
    unit_price DECIMAL(10,2) NOT NULL COMMENT '单价',
    discount_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '折扣金额',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '总金额',
    payment_method TINYINT NOT NULL COMMENT '支付方式：1-现金，2-微信，3-支付宝，4-银行卡',
    sale_type TINYINT NOT NULL COMMENT '销售类型：1-在线销售，2-窗口销售',
    promotion_id BIGINT COMMENT '促销活动ID',
    operator_id BIGINT COMMENT '操作员ID',
    remark VARCHAR(200) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_sale_no (sale_no),
    INDEX idx_member_id (member_id),
    INDEX idx_ticket_type_id (ticket_type_id),
    INDEX idx_create_time (create_time),
    INDEX idx_sale_type (sale_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='票务销售记录表';

-- ============================================
-- 6. 入场核销记录表
-- ============================================
CREATE TABLE IF NOT EXISTS entry_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    member_id BIGINT COMMENT '会员ID',
    member_card_id BIGINT COMMENT '会员卡ID',
    ticket_sale_id BIGINT COMMENT '单次票销售记录ID',
    entry_type TINYINT NOT NULL COMMENT '入场类型：1-会员卡，2-单次票',
    entry_time DATETIME NOT NULL COMMENT '入场时间',
    exit_time DATETIME COMMENT '出场时间',
    device_type TINYINT COMMENT '设备类型：1-闸机，2-手持设备',
    status TINYINT DEFAULT 1 COMMENT '状态：1-已入场，2-已出场',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_member_id (member_id),
    INDEX idx_member_card_id (member_card_id),
    INDEX idx_entry_time (entry_time),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入场核销记录表';

-- ============================================
-- 7. 储物柜表
-- ============================================
CREATE TABLE IF NOT EXISTS locker (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    locker_no VARCHAR(50) UNIQUE NOT NULL COMMENT '储物柜编号',
    area VARCHAR(50) COMMENT '区域（男更衣室、女更衣室等）',
    status TINYINT DEFAULT 0 COMMENT '状态：0-空闲，1-使用中，2-故障',
    open_method TINYINT COMMENT '开锁方式：1-手环，2-二维码',
    bind_code VARCHAR(100) COMMENT '绑定码（手环号或二维码）',
    start_time DATETIME COMMENT '开始使用时间',
    end_time DATETIME COMMENT '结束使用时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_locker_no (locker_no),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='储物柜表';

-- ============================================
-- 8. 教练表
-- ============================================
CREATE TABLE IF NOT EXISTS coach (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    gender TINYINT COMMENT '性别：1-男，2-女',
    level VARCHAR(50) COMMENT '教练等级',
    specialty VARCHAR(200) COMMENT '专长',
    introduction TEXT COMMENT '简介',
    status TINYINT DEFAULT 1 COMMENT '状态：1-在职，0-离职',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_name (name),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教练表';

-- ============================================
-- 9. 游泳课程表
-- ============================================
CREATE TABLE IF NOT EXISTS course (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    course_name VARCHAR(100) NOT NULL COMMENT '课程名称',
    coach_id BIGINT NOT NULL COMMENT '教练ID',
    course_type VARCHAR(50) COMMENT '课程类型（初级、中级、高级等）',
    total_hours INT NOT NULL COMMENT '总课时',
    price DECIMAL(10,2) NOT NULL COMMENT '价格',
    max_students INT COMMENT '最大学员数',
    start_date DATE COMMENT '开课日期',
    end_date DATE COMMENT '结课日期',
    schedule_time VARCHAR(200) COMMENT '上课时间安排',
    description TEXT COMMENT '课程描述',
    status TINYINT DEFAULT 1 COMMENT '状态：1-报名中，2-进行中，3-已结课，0-已取消',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_coach_id (coach_id),
    INDEX idx_status (status),
    INDEX idx_start_date (start_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='游泳课程表';

-- ============================================
-- 10. 课程报名表
-- ============================================
CREATE TABLE IF NOT EXISTS course_enrollment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    enrollment_time DATETIME NOT NULL COMMENT '报名时间',
    payment_amount DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    payment_method TINYINT NOT NULL COMMENT '支付方式：1-现金，2-微信，3-支付宝，4-银行卡',
    status TINYINT DEFAULT 1 COMMENT '状态：1-已报名，2-已完成，0-已退课',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_course_id (course_id),
    INDEX idx_member_id (member_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程报名表';

-- ============================================
-- 11. 课时记录表
-- ============================================
CREATE TABLE IF NOT EXISTS course_attendance (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    enrollment_id BIGINT NOT NULL COMMENT '报名ID',
    member_id BIGINT NOT NULL COMMENT '会员ID',
    attendance_date DATE NOT NULL COMMENT '上课日期',
    attendance_time DATETIME COMMENT '签到时间',
    status TINYINT DEFAULT 0 COMMENT '状态：0-未签到，1-已签到，2-请假，3-缺勤',
    remark VARCHAR(200) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_course_id (course_id),
    INDEX idx_enrollment_id (enrollment_id),
    INDEX idx_member_id (member_id),
    INDEX idx_attendance_date (attendance_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课时记录表';

-- ============================================
-- 12. 管理员表
-- ============================================
CREATE TABLE IF NOT EXISTS admin (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) COMMENT '手机号',
    role VARCHAR(50) DEFAULT 'operator' COMMENT '角色：admin-管理员，operator-操作员',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_username (username),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- ============================================
-- 13. 经营数据统计表
-- ============================================
CREATE TABLE IF NOT EXISTS business_statistics (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    stat_date DATE NOT NULL COMMENT '统计日期',
    stat_type VARCHAR(50) NOT NULL COMMENT '统计类型：daily-日统计，monthly-月统计，yearly-年统计',
    ticket_sales_count INT DEFAULT 0 COMMENT '票务销售数量',
    ticket_sales_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '票务销售金额',
    entry_count INT DEFAULT 0 COMMENT '入场人数',
    course_sales_count INT DEFAULT 0 COMMENT '课程销售数量',
    course_sales_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '课程销售金额',
    member_count INT DEFAULT 0 COMMENT '会员数量',
    new_member_count INT DEFAULT 0 COMMENT '新增会员数量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    UNIQUE KEY uk_stat_date_type (stat_date, stat_type),
    INDEX idx_stat_date (stat_date),
    INDEX idx_stat_type (stat_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='经营数据统计表';

-- ============================================
-- 初始数据
-- ============================================

-- 插入默认管理员账号（用户名：admin，密码：admin123）
INSERT INTO admin (username, password, name, role, status) VALUES 
('admin', 'admin123', '系统管理员', 'admin', 1)
ON DUPLICATE KEY UPDATE password = VALUES(password);

-- 插入示例票务类型
INSERT INTO ticket_type (type_name, price, duration_days, times, description, status) VALUES
('单次票', 50.00, NULL, 1, '单次入场票', 1),
('10次卡', 450.00, 90, 10, '10次卡，有效期90天', 1),
('20次卡', 800.00, 180, 20, '20次卡，有效期180天', 1),
('月卡', 300.00, 30, NULL, '月卡，有效期30天', 1),
('季卡', 800.00, 90, NULL, '季卡，有效期90天', 1),
('年卡', 2800.00, 365, NULL, '年卡，有效期365天', 1)
ON DUPLICATE KEY UPDATE type_name = VALUES(type_name);

-- ============================================
-- 数据库结构说明
-- ============================================
-- 1. 所有表都包含逻辑删除字段（deleted）
-- 2. 所有表都包含创建时间和更新时间字段
-- 3. 已删除无用字段：
--    - locker表的current_member_id和current_entry_record_id
--    - entry_record表的device_no
--    - locker_record表（整个表已删除）
-- 4. 所有表使用InnoDB引擎，支持事务
-- 5. 字符集使用utf8mb4，支持emoji等特殊字符
