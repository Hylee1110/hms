package com.hms.server.service;

import com.hms.server.dto.auth.RegisterRequest;
import com.hms.server.dto.health.HealthDailyVO;
import com.hms.server.dto.health.HeartStreamData;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.url=jdbc:h2:mem:hms_health_test;DB_CLOSE_DELAY=-1;MODE=MySQL;DATABASE_TO_LOWER=true",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.sql.init.mode=always",
                "spring.sql.init.schema-locations=classpath:sql/users.sql,classpath:sql/user_body_metrics.sql,classpath:sql/health_daily.sql",
                "mybatis.configuration.log-impl=org.apache.ibatis.logging.nologging.NoLoggingImpl"
        }
)
@Transactional
class HealthDailyIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private HeartStreamService heartStreamService;

    @Autowired
    private HealthDailyService healthDailyService;

    @Test
    void ingestShouldUpsertHealthDaily() {
        Integer userId = registerNormalUser("health_daily_001");

        Map<String, String> first = new HashMap<>();
        first.put("userId", String.valueOf(userId));
        first.put("heartRate", "80");
        first.put("avgHeartRate", "80");
        first.put("maxHeartRate", "80");
        first.put("stressLevel", "26");
        first.put("bodyBattery", "71");
        first.put("device", "Forerunner255");
        HeartStreamService.IngestResult firstResult = heartStreamService.ingest(first);
        assertTrue(firstResult.ok());
        Integer firstSleepDuration = healthDailyService.getTodayByUserId(userId).getSleepDuration();
        assertNotNull(firstSleepDuration);
        assertTrue(firstSleepDuration >= 240 && firstSleepDuration <= 720);

        Map<String, String> second = new HashMap<>();
        second.put("userId", String.valueOf(userId));
        second.put("heartRate", "100");
        second.put("avgHeartRate", "90");
        second.put("maxHeartRate", "100");
        second.put("device", "Forerunner255");
        HeartStreamService.IngestResult secondResult = heartStreamService.ingest(second);
        assertTrue(secondResult.ok());

        HealthDailyVO today = healthDailyService.getTodayByUserId(userId);
        assertNotNull(today);
        assertEquals(userId, today.getUserId());
        assertEquals(90, today.getAvgHeartRate());
        assertEquals(100, today.getMaxHeartRate());
        assertEquals(26, today.getStressLevel());
        assertEquals(71, today.getBodyBattery());
        assertEquals(firstSleepDuration, today.getSleepDuration());

        HeartStreamData latest = secondResult.data();
        assertNotNull(latest);
        assertEquals(userId, latest.getUserId());
        assertEquals(90, latest.getAvgHeartRate());
    }

    private Integer registerNormalUser(String username) {
        RegisterRequest req = new RegisterRequest();
        req.setUsername(username);
        req.setPassword("123456");
        req.setRealName("Tester");
        return userService.register(req).getUserId();
    }
}
