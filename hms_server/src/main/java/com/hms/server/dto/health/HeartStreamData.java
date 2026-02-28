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
    private Integer heartRate;
    private Integer steps;
    private Integer calories;
    private Integer distanceCm;
    private String device;
    private Long timestamp;
    private Long receivedAt;
    private Map<String, String> rawQuery;

    public static HeartStreamData initial() {
        return HeartStreamData.builder()
                .heartRate(0)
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

