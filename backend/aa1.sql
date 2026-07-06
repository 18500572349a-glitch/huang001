DROP DATABASE IF EXISTS campus_trade;
CREATE DATABASE campus_trade DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_trade;

-- 用户表：学生端登录、个人资料、收货地址
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `student_id` VARCHAR(20) NOT NULL COMMENT '学号',
    `username` VARCHAR(50) NOT NULL COMMENT '昵称',
    `password` VARCHAR(255) NOT NULL COMMENT 'MD5 加密密码',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
    `college` VARCHAR(100) DEFAULT NULL COMMENT '学院',
    `dormitory` VARCHAR(100) DEFAULT NULL COMMENT '宿舍',
    `address` VARCHAR(255) DEFAULT NULL COMMENT '收货地址',
    `status` TINYINT DEFAULT 1 COMMENT '1-正常，0-冻结',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 商品分类表
CREATE TABLE `category` (
    `id` INT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 商品表
CREATE TABLE `product` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(100) NOT NULL COMMENT '商品标题',
    `description` TEXT COMMENT '商品描述',
    `price` DECIMAL(10,2) NOT NULL COMMENT '现价',
    `original_price` DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
    `category_id` INT NOT NULL COMMENT '分类 ID',
    `condition` TINYINT DEFAULT NULL COMMENT '1-全新，2-几乎全新，3-有使用痕迹',
    `trade_type` TINYINT DEFAULT NULL COMMENT '1-面交，2-邮寄，3-均可',
    `place` VARCHAR(255) DEFAULT NULL COMMENT '交易地点',
    `status` TINYINT DEFAULT 0 COMMENT '0-待审核，1-在售，2-已售出，3-已下架',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `user_id` BIGINT NOT NULL COMMENT '发布者 ID',
    `image_url` VARCHAR(512) DEFAULT NULL COMMENT '商品图片',
    `favorite_count` INT DEFAULT 0 COMMENT '收藏数量',
    `hot_flag` TINYINT(1) DEFAULT 0 COMMENT '是否首页热门',
    `recommend_flag` TINYINT(1) DEFAULT 0 COMMENT '是否首页推荐',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category_id`),
    KEY `idx_user` (`user_id`),
    KEY `idx_hot_flag` (`hot_flag`),
    KEY `idx_recommend_flag` (`recommend_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 订单表
CREATE TABLE `order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_sn` VARCHAR(40) NOT NULL COMMENT '订单编号',
    `product_id` BIGINT NOT NULL COMMENT '商品 ID',
    `buyer_id` BIGINT NOT NULL COMMENT '买家 ID',
    `seller_id` BIGINT NOT NULL COMMENT '卖家 ID',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '订单金额',
    `status` TINYINT DEFAULT 0 COMMENT '0-待付款，1-待发货，2-待收货，3-已完成，4-已取消',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_sn` (`order_sn`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 收藏表
CREATE TABLE `favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户 ID',
    `product_id` BIGINT NOT NULL COMMENT '商品 ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 购物车表
CREATE TABLE `cart` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户 ID',
    `product_id` BIGINT NOT NULL COMMENT '商品 ID',
    `quantity` INT DEFAULT 1 COMMENT '数量',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 消息表
CREATE TABLE `message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `from_user_id` BIGINT NOT NULL COMMENT '发送者 ID',
    `to_user_id` BIGINT NOT NULL COMMENT '接收者 ID',
    `product_id` BIGINT DEFAULT NULL COMMENT '关联商品 ID',
    `content` TEXT COMMENT '消息内容',
    `is_read` TINYINT DEFAULT 0 COMMENT '0-未读，1-已读',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

-- 订单评价表：买家确认收货后可评价交易体验
CREATE TABLE `review` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_id` BIGINT NOT NULL COMMENT '订单 ID',
    `product_id` BIGINT NOT NULL COMMENT '商品 ID',
    `buyer_id` BIGINT NOT NULL COMMENT '买家 ID',
    `seller_id` BIGINT NOT NULL COMMENT '卖家 ID',
    `rating` TINYINT NOT NULL COMMENT '评分：1-5 星',
    `content` VARCHAR(255) DEFAULT NULL COMMENT '评价内容',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单评价表';

-- 议价表：买家出价，卖家接受后生成待付款订单
CREATE TABLE `bargain_offer` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `product_id` BIGINT NOT NULL COMMENT '商品 ID',
    `buyer_id` BIGINT NOT NULL COMMENT '买家 ID',
    `seller_id` BIGINT NOT NULL COMMENT '卖家 ID',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '出价金额',
    `message` VARCHAR(255) DEFAULT NULL COMMENT '买家留言',
    `status` TINYINT DEFAULT 0 COMMENT '0-待处理，1-已接受，2-已拒绝',
    `seller_reply` VARCHAR(255) DEFAULT NULL COMMENT '卖家回复',
    `order_id` BIGINT DEFAULT NULL COMMENT '接受后生成的订单 ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_offer_buyer` (`buyer_id`),
    KEY `idx_offer_seller` (`seller_id`),
    KEY `idx_offer_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品议价表';

-- 退款/纠纷表：订单参与方发起，卖家或管理员处理
CREATE TABLE `refund_request` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_id` BIGINT NOT NULL COMMENT '订单 ID',
    `product_id` BIGINT NOT NULL COMMENT '商品 ID',
    `buyer_id` BIGINT NOT NULL COMMENT '买家 ID',
    `seller_id` BIGINT NOT NULL COMMENT '卖家 ID',
    `applicant_id` BIGINT NOT NULL COMMENT '申请人 ID',
    `type` VARCHAR(20) DEFAULT 'refund' COMMENT 'refund-退款，dispute-纠纷',
    `reason` VARCHAR(100) NOT NULL COMMENT '原因',
    `detail` VARCHAR(500) DEFAULT NULL COMMENT '补充说明',
    `status` TINYINT DEFAULT 0 COMMENT '0-待处理，1-已同意，2-已拒绝，3-平台已处理，4-已取消',
    `handle_note` VARCHAR(500) DEFAULT NULL COMMENT '处理说明',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_refund_order` (`order_id`),
    KEY `idx_refund_buyer` (`buyer_id`),
    KEY `idx_refund_seller` (`seller_id`),
    KEY `idx_refund_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退款纠纷表';

-- 浏览历史表：同一用户同一商品只保留最近一次浏览时间
CREATE TABLE `browse_history` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户 ID',
    `product_id` BIGINT NOT NULL COMMENT '商品 ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`),
    KEY `idx_user_time` (`user_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='浏览历史表';

-- 系统通知表：订单、审核、评价、举报处理等事件通知用户
CREATE TABLE `notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '接收用户 ID',
    `type` VARCHAR(30) NOT NULL COMMENT '通知类型',
    `title` VARCHAR(100) NOT NULL COMMENT '标题',
    `content` VARCHAR(500) DEFAULT NULL COMMENT '内容',
    `related_id` BIGINT DEFAULT NULL COMMENT '关联业务 ID',
    `is_read` TINYINT DEFAULT 0 COMMENT '0-未读，1-已读',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_read` (`user_id`, `is_read`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统通知表';

-- 用户举报表：当前前端只开放商品举报，target_type 预留扩展
CREATE TABLE `report` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `report_user_id` BIGINT NOT NULL COMMENT '举报人 ID',
    `target_type` TINYINT NOT NULL COMMENT '1-商品，2-用户，3-消息',
    `target_id` BIGINT NOT NULL COMMENT '被举报对象 ID',
    `reason` VARCHAR(100) NOT NULL COMMENT '举报原因',
    `detail` VARCHAR(500) DEFAULT NULL COMMENT '补充说明',
    `status` TINYINT DEFAULT 0 COMMENT '0-待处理，1-已处理，2-已驳回',
    `handle_note` VARCHAR(500) DEFAULT NULL COMMENT '处理备注',
    `admin_id` BIGINT DEFAULT NULL COMMENT '处理管理员 ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `handle_time` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户举报表';

-- 管理员表
CREATE TABLE `admin` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL COMMENT '管理员账号',
    `password` VARCHAR(255) NOT NULL COMMENT 'MD5 加密密码',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '管理员昵称',
    `role` TINYINT DEFAULT 1 COMMENT '1-超级管理员，2-普通管理员',
    `status` TINYINT DEFAULT 1 COMMENT '1-启用，0-禁用',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

INSERT INTO `category` (`id`, `name`) VALUES
(1, '教材书籍'),
(2, '数码电子'),
(3, '服饰鞋包'),
(4, '生活日用'),
(5, '运动户外'),
(6, '乐器文具'),
(7, '美妆护肤'),
(8, '其他好物');

-- 默认密码均为 123456，MD5：e10adc3949ba59abbe56e057f20f883e
INSERT INTO `user` (`id`, `student_id`, `username`, `avatar`, `password`, `phone`, `college`, `dormitory`, `address`, `status`) VALUES
(1, '20260001', '胡同学', '/uploads/avatars/HU1.png', 'e10adc3949ba59abbe56e057f20f883e', '13800001001', '计算机学院', '1栋 301', '南校区 1栋 301', 1),
(2, '20260002', '刘同学', '/uploads/avatars/LIU1.png', 'e10adc3949ba59abbe56e057f20f883e', '13800001002', '商学院', '2栋 508', '东校区 2栋 508', 1);

INSERT INTO `admin` (`username`, `password`, `nickname`, `role`, `status`) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '超级管理员', 1, 1);

INSERT INTO `product` (`id`, `title`, `description`, `price`, `original_price`, `category_id`, `condition`, `trade_type`, `place`, `status`, `view_count`, `user_id`, `image_url`, `favorite_count`, `hot_flag`, `recommend_flag`) VALUES
(1, '高等数学第七版上下册', '教材保存较好，适合大一同学复习使用。', 25.00, 68.00, 1, 2, 1, '南校区图书馆门口', 1, 128, 1, '/uploads/数学.png', 23, 0, 1),
(2, 'iPad Air 5 64G 星光色', '配件齐全，带原装充电器，适合学习记笔记。', 2800.00, 4799.00, 2, 2, 3, '东校区教学楼', 1, 356, 1, '/uploads/ipad.png', 67, 1, 1),
(3, '考研政治资料全套', '2025 版资料，只写了少量笔记。', 30.00, 120.00, 1, 2, 1, '东校区食堂门口', 1, 534, 2, '/uploads/考研.png', 112, 1, 0),
(4, 'Nike AF1 白色 42 码', '穿过两次，成色较好。', 299.00, 799.00, 3, 2, 1, '西校区操场', 1, 245, 2, '/uploads/鞋子.png', 78, 1, 0),
(5, '罗技 MX Master 3S 鼠标', '深灰色，九五新，适合办公和学习。', 399.00, 749.00, 2, 2, 1, '南校区宿舍楼下', 1, 198, 1, '/uploads/鼠标.png', 45, 0, 1),
(6, '简约台灯', '白色台灯，可调亮度。', 35.00, 89.00, 4, 3, 1, '北校区快递站', 1, 89, 2, '/uploads/灯.png', 12, 0, 1),
(7, '入门尤克里里 23 寸', '桃花芯木，初学者套装。', 120.00, 298.00, 6, 2, 1, '东校区活动中心', 1, 156, 1, '/uploads/吉他.png', 34, 0, 0),
(8, 'CPA 注会全套教材', '2024 版 6 科教材，适合备考。', 80.00, 360.00, 1, 3, 1, '北校区图书馆', 1, 312, 2, '/uploads/CPA.png', 56, 1, 1),
(9, '待审核示例商品', '这是一条用于演示管理员审核流程的商品，审核通过后才会在前台展示。', 50.00, 99.00, 8, 2, 1, '南湖校区', 0, 0, 1, NULL, 0, 0, 0);

INSERT INTO `favorite` (`user_id`, `product_id`) VALUES
(1, 3),
(1, 4),
(2, 1);

INSERT INTO `cart` (`user_id`, `product_id`, `quantity`) VALUES
(1, 3, 1),
(1, 4, 1),
(2, 1, 1);

INSERT INTO `order` (`order_sn`, `product_id`, `buyer_id`, `seller_id`, `amount`, `status`, `create_time`, `update_time`) VALUES
('ORD202607040001', 3, 1, 2, 30.00, 0, NOW(), NULL),
('ORD202607040002', 1, 2, 1, 25.00, 3, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW());

INSERT INTO `review` (`order_id`, `product_id`, `buyer_id`, `seller_id`, `rating`, `content`) VALUES
(2, 1, 2, 1, 5, '教材保存很好，线下交易也很顺利。');

INSERT INTO `bargain_offer` (`product_id`, `buyer_id`, `seller_id`, `amount`, `message`, `status`, `seller_reply`) VALUES
(2, 2, 1, 2600.00, '同校自取，价格还能少一点吗？', 0, NULL);

INSERT INTO `refund_request` (`order_id`, `product_id`, `buyer_id`, `seller_id`, `applicant_id`, `type`, `reason`, `detail`, `status`) VALUES
(2, 1, 2, 1, 2, 'dispute', '演示纠纷流程', '用于后台处理退款纠纷的示例数据。', 0);

INSERT INTO `browse_history` (`user_id`, `product_id`, `create_time`) VALUES
(1, 3, DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(1, 4, DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(2, 1, DATE_SUB(NOW(), INTERVAL 30 MINUTE));

INSERT INTO `notification` (`user_id`, `type`, `title`, `content`, `related_id`, `is_read`) VALUES
(1, 'audit', '商品审核通过', '你发布的商品已通过审核并上架。', 1, 0),
(2, 'order', '订单已完成', '买家已确认收货，可以查看交易评价。', 2, 0);

INSERT INTO `message` (`from_user_id`, `to_user_id`, `product_id`, `content`, `is_read`) VALUES
(1, 2, 3, '你好，考研资料还在吗？', 1),
(2, 1, 3, '还在，可以在东校区食堂门口交易。', 0);
