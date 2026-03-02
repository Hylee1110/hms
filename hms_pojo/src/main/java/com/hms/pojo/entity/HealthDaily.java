package com.hms.pojo.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Daily health summary mapped to table health_daily.
 */
@Data
public class HealthDaily implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Integer userId;
    private LocalDate recordDate;

    private Integer avgHeartRate;
    private Integer restingHeartRate;
    private Integer maxHeartRate;

    private Integer stressLevel;
    private Integer bodyBattery;

    private Integer sleepDuration;
    private Integer deepSleep;
    private Integer lightSleep;
    private Integer remSleep;
}
