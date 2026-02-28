package com.hms.server.controller;

import com.hms.common.result.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 健康检查 / 示例接口（供前端调用）
 */
@RestController
@RequestMapping("/health")
public class HealthController {

    @GetMapping
    public Result<Map<String, Object>> health() {
        return Result.success(Map.of(
                "status", "UP",
                "application", "hms-server",
                "description", "Health Management System",
                "timestamp", System.currentTimeMillis()
        ));
    }
}
