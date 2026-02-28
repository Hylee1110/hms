-- 用户表（与 API 文档、建表语句一致）
CREATE TABLE IF NOT EXISTS `users` (
    `user_id` INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID，主键，自增',
    `username` VARCHAR(32) NOT NULL COMMENT '用户名，唯一，用于登录',
    `password` VARCHAR(32) NOT NULL COMMENT '密码，MD5加密存储',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `id_card` VARCHAR(18) DEFAULT NULL COMMENT '身份证号码',
    `age` TINYINT UNSIGNED DEFAULT NULL COMMENT '年龄，根据身份证自动计算',
    `gender` TINYINT(1) DEFAULT NULL COMMENT '性别：0表示女，1表示男，根据身份证识别',
    `register_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`user_id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_id_card` (`id_card`),
    KEY `idx_register_time` (`register_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';
