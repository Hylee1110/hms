package com.hms;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * HMS（Health Management System - 健康管理系统）主启动类
 */
@SpringBootApplication
@MapperScan("com.hms.server.mapper")
@Slf4j
public class HmsApplication {
    public static void main(String[] args) {
        SpringApplication.run(HmsApplication.class, args);
        log.info("HMS启动成功");
    }
}
