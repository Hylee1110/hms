package com.hms.server.service;

import com.hms.pojo.entity.HealthDaily;
import com.hms.server.dto.health.HealthDailyVO;
import com.hms.server.dto.health.HeartStreamData;
import com.hms.server.mapper.HealthDailyMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class HealthDailyService {

    private static final int MAX_DAYS = 60;
    private static final int SLEEP_MIN_MINUTES = 4 * 60;
    private static final int SLEEP_MAX_MINUTES = 12 * 60;

    private final HealthDailyMapper healthDailyMapper;

    public HealthDailyVO getTodayByUserId(Integer userId) {
        HealthDaily daily = healthDailyMapper.selectByUserAndDate(userId, LocalDate.now());
        return toVO(daily);
    }

    public List<HealthDailyVO> listRecentByUserId(Integer userId, Integer days) {
        int safeDays = 7;
        if (days != null) {
            safeDays = Math.max(1, Math.min(days, MAX_DAYS));
        }
        return healthDailyMapper.selectRecentByUserId(userId, safeDays)
                .stream()
                .map(this::toVO)
                .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void upsertFromStream(HeartStreamData data) {
        if (data == null || data.getUserId() == null) {
            return;
        }

        Integer userId = data.getUserId();
        LocalDate recordDate = resolveRecordDate(data);
        HealthDaily existing = healthDailyMapper.selectByUserAndDate(userId, recordDate);

        if (existing == null) {
            HealthDaily insert = new HealthDaily();
            insert.setUserId(userId);
            insert.setRecordDate(recordDate);
            insert.setAvgHeartRate(firstNonNull(data.getAvgHeartRate(), data.getHeartRate()));
            insert.setRestingHeartRate(data.getRestingHeartRate());
            insert.setMaxHeartRate(firstNonNull(data.getMaxHeartRate(), data.getHeartRate()));
            insert.setStressLevel(data.getStressLevel());
            insert.setBodyBattery(data.getBodyBattery());
            insert.setSleepDuration(generateRandomSleepDuration());
            healthDailyMapper.insert(insert);
            return;
        }

        HealthDaily update = new HealthDaily();
        update.setUserId(userId);
        update.setRecordDate(recordDate);
        update.setAvgHeartRate(firstNonNull(data.getAvgHeartRate(), existing.getAvgHeartRate(), data.getHeartRate()));
        update.setRestingHeartRate(firstNonNull(data.getRestingHeartRate(), existing.getRestingHeartRate()));
        update.setMaxHeartRate(max(existing.getMaxHeartRate(), firstNonNull(data.getMaxHeartRate(), data.getHeartRate())));
        update.setStressLevel(firstNonNull(data.getStressLevel(), existing.getStressLevel()));
        update.setBodyBattery(firstNonNull(data.getBodyBattery(), existing.getBodyBattery()));
        update.setSleepDuration(ensureDailySleepDuration(existing.getSleepDuration()));
        healthDailyMapper.updateByUserAndDate(update);
    }

    private LocalDate resolveRecordDate(HeartStreamData data) {
        if (data != null && data.getTimestamp() != null && data.getTimestamp() > 0) {
            return Instant.ofEpochSecond(data.getTimestamp())
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();
        }
        return LocalDate.now();
    }

    private Integer max(Integer a, Integer b) {
        if (a == null) {
            return b;
        }
        if (b == null) {
            return a;
        }
        return Math.max(a, b);
    }

    private Integer firstNonNull(Integer... values) {
        if (values == null) {
            return null;
        }
        for (Integer value : values) {
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private Integer generateRandomSleepDuration() {
        return ThreadLocalRandom.current().nextInt(SLEEP_MIN_MINUTES, SLEEP_MAX_MINUTES + 1);
    }

    // Generate once per day; keep unchanged afterwards.
    private Integer ensureDailySleepDuration(Integer existingSleepDuration) {
        if (existingSleepDuration != null && existingSleepDuration > 0) {
            return existingSleepDuration;
        }
        return generateRandomSleepDuration();
    }

    private HealthDailyVO toVO(HealthDaily daily) {
        if (daily == null) {
            return null;
        }
        return HealthDailyVO.builder()
                .id(daily.getId())
                .userId(daily.getUserId())
                .recordDate(daily.getRecordDate())
                .avgHeartRate(daily.getAvgHeartRate())
                .restingHeartRate(daily.getRestingHeartRate())
                .maxHeartRate(daily.getMaxHeartRate())
                .stressLevel(daily.getStressLevel())
                .bodyBattery(daily.getBodyBattery())
                .sleepDuration(daily.getSleepDuration())
                .build();
    }
}
