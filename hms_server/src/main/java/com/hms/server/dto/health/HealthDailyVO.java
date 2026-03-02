package com.hms.server.dto.health;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class HealthDailyVO {
    private Long id;
    private Integer userId;
    private LocalDate recordDate;

    private Integer avgHeartRate;
    private Integer restingHeartRate;
    private Integer maxHeartRate;

    private Integer stressLevel;
    private Integer bodyBattery;

    private Integer sleepDuration;
}
