-- ============================================================
-- 藏品拍卖系统数据库设计
-- 所有表均无外键，使用通用字段类型
-- ============================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS auction_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE auction_system;

-- ============================================================
-- 1. 权限管理模块
-- ============================================================

-- 管理员表
CREATE TABLE IF NOT EXISTS admin (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(加密存储)',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- 角色表
CREATE TABLE IF NOT EXISTS role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(200) COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 权限表
CREATE TABLE IF NOT EXISTS permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    permission_name VARCHAR(50) NOT NULL COMMENT '权限名称',
    permission_code VARCHAR(100) NOT NULL COMMENT '权限编码',
    parent_id BIGINT DEFAULT 0 COMMENT '父权限ID',
    menu_type TINYINT DEFAULT 1 COMMENT '类型：1-菜单，2-按钮',
    icon VARCHAR(100) COMMENT '图标',
    path VARCHAR(200) COMMENT '路由路径',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 管理员角色关联表
CREATE TABLE IF NOT EXISTS admin_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    admin_id BIGINT NOT NULL COMMENT '管理员ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员角色关联表';

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS role_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- ============================================================
-- 2. 用户模块（H5端用户）
-- ============================================================

CREATE TABLE IF NOT EXISTS h5_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    phone VARCHAR(20) NOT NULL UNIQUE COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='H5用户表';

-- ============================================================
-- 3. 藏品管理模块
-- ============================================================

CREATE TABLE IF NOT EXISTS item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    item_name VARCHAR(100) NOT NULL COMMENT '藏品名称',
    description TEXT COMMENT '藏品介绍',
    main_image VARCHAR(255) COMMENT '主图',
    start_price DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '起拍价',
    min_increase DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '每次最低加价',
    buy_now_price DECIMAL(10,2) DEFAULT NULL COMMENT '一口价',
    auction_duration INT DEFAULT 30 COMMENT '拍卖时长（分钟）',
    auction_status TINYINT DEFAULT 0 COMMENT '拍卖状态：0-未开始，1-拍卖中，2-已结束',
    start_time DATETIME DEFAULT NULL COMMENT '开始时间',
    end_time DATETIME DEFAULT NULL COMMENT '结束时间',
    current_price DECIMAL(10,2) DEFAULT NULL COMMENT '当前最高价',
    highest_bidder_id BIGINT DEFAULT NULL COMMENT '当前最高出价人ID',
    status TINYINT DEFAULT 1 COMMENT '状态：0-下架，1-上架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='藏品表';

-- 藏品图片表
CREATE TABLE IF NOT EXISTS item_image (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    item_id BIGINT NOT NULL COMMENT '藏品ID',
    image_url VARCHAR(255) NOT NULL COMMENT '图片URL',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='藏品图片表';

-- ============================================================
-- 4. 拍卖记录模块
-- ============================================================

CREATE TABLE IF NOT EXISTS auction_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    item_id BIGINT NOT NULL COMMENT '藏品ID',
    user_id BIGINT NOT NULL COMMENT '出价用户ID',
    bid_price DECIMAL(10,2) NOT NULL COMMENT '出价金额',
    bid_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '出价时间',
    is_highest TINYINT DEFAULT 0 COMMENT '是否是当前最高价：0-否，1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拍卖记录表';

-- ============================================================
-- 5. 订单模块
-- ============================================================

CREATE TABLE IF NOT EXISTS order_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
    item_id BIGINT NOT NULL COMMENT '藏品ID',
    item_name VARCHAR(100) NOT NULL COMMENT '藏品名称',
    item_image VARCHAR(255) COMMENT '藏品图片',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    user_name VARCHAR(50) NOT NULL COMMENT '用户姓名',
    user_phone VARCHAR(20) NOT NULL COMMENT '用户手机号',
    order_type TINYINT NOT NULL COMMENT '订单类型：1-一口价购买，2-拍卖竞得',
    order_price DECIMAL(10,2) NOT NULL COMMENT '订单价格',
    order_status TINYINT DEFAULT 1 COMMENT '订单状态：1-待付款，2-已付款，3-已发货，4-已完成，5-已取消',
    pay_time DATETIME DEFAULT NULL COMMENT '付款时间',
    delivery_time DATETIME DEFAULT NULL COMMENT '发货时间',
    complete_time DATETIME DEFAULT NULL COMMENT '完成时间',
    cancel_time DATETIME DEFAULT NULL COMMENT '取消时间',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否，1-是'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 初始化管理员账号（密码：123456，使用BCrypt加密）
INSERT INTO admin (username, password, real_name, phone, status) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '超级管理员', '13800138000', 1);

-- 初始化角色
INSERT INTO role (role_name, role_code, description, status) VALUES 
('超级管理员', 'SUPER_ADMIN', '拥有所有权限', 1),
('普通管理员', 'ADMIN', '普通管理权限', 1);

-- 初始化权限（菜单）
INSERT INTO permission (permission_name, permission_code, parent_id, menu_type, icon, path, sort, status) VALUES 
('系统管理', 'system', 0, 1, 'setting', '/system', 1, 1),
('用户管理', 'system:admin', 1, 1, 'user', '/system/admin', 11, 1),
('角色管理', 'system:role', 1, 1, 'team', '/system/role', 12, 1),
('权限管理', 'system:permission', 1, 1, 'lock', '/system/permission', 13, 1),
('藏品管理', 'item', 0, 1, 'gift', '/item', 2, 1),
('藏品列表', 'item:list', 5, 1, 'list', '/item/list', 21, 1),
('订单管理', 'order', 0, 1, 'order', '/order', 3, 1),
('订单列表', 'order:list', 7, 1, 'list', '/order/list', 31, 1),
('H5用户管理', 'h5user', 0, 1, 'mobile', '/h5user', 4, 1),
('用户列表', 'h5user:list', 9, 1, 'list', '/h5user/list', 41, 1);

-- 管理员角色关联
INSERT INTO admin_role (admin_id, role_id) VALUES (1, 1);

-- 角色权限关联（超级管理员拥有所有权限）
INSERT INTO role_permission (role_id, permission_id) VALUES 
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10);

-- 创建索引优化查询
CREATE INDEX idx_admin_username ON admin(username);
CREATE INDEX idx_h5user_phone ON h5_user(phone);
CREATE INDEX idx_item_status ON item(status);
CREATE INDEX idx_item_auction_status ON item(auction_status);
CREATE INDEX idx_auction_record_item ON auction_record(item_id);
CREATE INDEX idx_auction_record_user ON auction_record(user_id);
CREATE INDEX idx_order_no ON order_info(order_no);
CREATE INDEX idx_order_user ON order_info(user_id);
CREATE INDEX idx_order_status ON order_info(order_status);
