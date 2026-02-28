CREATE TABLE `user_body_metrics` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    `height` DECIMAL(5,2) NOT NULL COMMENT '身高（cm）',
    `weight` DECIMAL(5,2) NOT NULL COMMENT '体重（kg）',
    `bmi` DECIMAL(4,2) NOT NULL COMMENT 'BMI指数',
    `standard_weight` DECIMAL(5,2) NOT NULL COMMENT '标准体重（kg）',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_updated_at` (`updated_at`)

) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户基础身体指标表';

