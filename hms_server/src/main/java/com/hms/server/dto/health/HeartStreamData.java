package com.hms.server.dto.health;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HeartStreamData {
    private Integer userId;
    private Integer heartRate;
    private Integer avgHeartRate;
    private Integer restingHeartRate;
    private Integer maxHeartRate;
    private Integer stressLevel;
    private Integer bodyBattery;
    private Integer sleepDuration;
    private Integer steps;
    private Integer calories;
    private Integer distanceCm;
    private String device;
    private Long timestamp;
    private Long receivedAt;
    private Map<String, String> rawQuery;

    public static HeartStreamData initial() {
        return HeartStreamData.builder()
                .userId(null)
                .heartRate(0)
                .avgHeartRate(0)
                .restingHeartRate(null)
                .maxHeartRate(0)
                .stressLevel(null)
                .bodyBattery(null)
                .sleepDuration(null)
                .steps(0)
                .calories(0)
                .distanceCm(0)
                .device("Unknown")
                .timestamp(0L)
                .receivedAt(0L)
                .rawQuery(new LinkedHashMap<>())
                .build();
    }
}
