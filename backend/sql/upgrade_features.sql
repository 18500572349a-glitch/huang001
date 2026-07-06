USE campus_trade;

CREATE TABLE IF NOT EXISTS `browse_history` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户 ID',
    `product_id` BIGINT NOT NULL COMMENT '商品 ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`),
    KEY `idx_user_time` (`user_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='浏览历史表';

CREATE TABLE IF NOT EXISTS `notification` (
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

CREATE TABLE IF NOT EXISTS `report` (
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

CREATE TABLE IF NOT EXISTS `bargain_offer` (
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

CREATE TABLE IF NOT EXISTS `refund_request` (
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

SET @add_hot_flag = IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'product' AND COLUMN_NAME = 'hot_flag') = 0,
    'ALTER TABLE `product` ADD COLUMN `hot_flag` TINYINT(1) DEFAULT 0 COMMENT ''是否首页热门'' AFTER `favorite_count`',
    'SELECT 1'
);
PREPARE stmt FROM @add_hot_flag;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_recommend_flag = IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'product' AND COLUMN_NAME = 'recommend_flag') = 0,
    'ALTER TABLE `product` ADD COLUMN `recommend_flag` TINYINT(1) DEFAULT 0 COMMENT ''是否首页推荐'' AFTER `hot_flag`',
    'SELECT 1'
);
PREPARE stmt FROM @add_recommend_flag;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE `product`
SET `hot_flag` = CASE WHEN `view_count` >= 240 THEN 1 ELSE `hot_flag` END,
    `recommend_flag` = CASE WHEN `favorite_count` >= 40 THEN 1 ELSE `recommend_flag` END;
