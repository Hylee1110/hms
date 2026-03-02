CREATE TABLE IF NOT EXISTS `health_daily` (
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    `user_id` INT UNSIGNED NOT NULL COMMENT 'user id',
    `record_date` DATE NOT NULL COMMENT 'date',

    `avg_heart_rate` SMALLINT UNSIGNED DEFAULT NULL COMMENT 'average heart rate',
    `resting_heart_rate` SMALLINT UNSIGNED DEFAULT NULL COMMENT 'resting heart rate',
    `max_heart_rate` SMALLINT UNSIGNED DEFAULT NULL COMMENT 'max heart rate',

    `stress_level` SMALLINT DEFAULT NULL COMMENT 'average stress score',

    `body_battery` SMALLINT DEFAULT NULL COMMENT 'body battery',

    `sleep_duration` INT DEFAULT NULL COMMENT 'sleep duration in minutes',
    `deep_sleep` INT DEFAULT NULL COMMENT 'deep sleep in minutes',
    `light_sleep` INT DEFAULT NULL COMMENT 'light sleep in minutes',
    `rem_sleep` INT DEFAULT NULL COMMENT 'rem sleep in minutes',

    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_date` (`user_id`, `record_date`),
    CONSTRAINT `fk_health_user` FOREIGN KEY (`user_id`) REFERENCES `users`(`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='daily health summary';
