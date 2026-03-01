CREATE TABLE IF NOT EXISTS `users` (
    `user_id` INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID，主键，自增',
    `username` VARCHAR(32) NOT NULL COMMENT '用户名，唯一，用于登录',
    `password` VARCHAR(32) NOT NULL COMMENT '密码，MD5加密存储',
    `role` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '用户角色：0普通用户，1管理员',
    `status` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '账号状态：0正常，1异常，2禁用',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `id_card` VARCHAR(18) DEFAULT NULL COMMENT '身份证号码',
    `age` TINYINT UNSIGNED DEFAULT NULL COMMENT '年龄，根据身份证自动计算',
    `gender` TINYINT(1) DEFAULT NULL COMMENT '性别：0表示女，1表示男',
    `register_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`user_id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_id_card` (`id_card`),
    KEY `idx_register_time` (`register_time`),
    KEY `idx_role` (`role`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_unicode_ci COMMENT='用户表';
