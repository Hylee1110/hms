package com.hms.server.service;

import com.hms.server.dto.health.HeartStreamData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

@Service
@Slf4j
public class HeartStreamService {

    private final AtomicReference<HeartStreamData> latestData = new AtomicReference<>(HeartStreamData.initial());
    private final Set<SseEmitter> sseClients = ConcurrentHashMap.newKeySet();

    private final AtomicLong requestCount = new AtomicLong(0);
    private final AtomicLong ingestCount = new AtomicLong(0);
    private final AtomicLong latestCount = new AtomicLong(0);
    private final AtomicLong eventsOpenCount = new AtomicLong(0);
    private final AtomicLong eventsCloseCount = new AtomicLong(0);
    private final AtomicLong lastRequestAt = new AtomicLong(0);
    private final AtomicLong lastIngestAt = new AtomicLong(0);
    private final AtomicReference<String> lastRequestPath = new AtomicReference<>("");

    private final ScheduledExecutorService heartbeatExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "heart-stream-sse-heartbeat");
        t.setDaemon(true);
        return t;
    });

    @PostConstruct
    public void startHeartbeat() {
        heartbeatExecutor.scheduleAtFixedRate(this::broadcastPing, 15, 15, TimeUnit.SECONDS);
    }

    @PreDestroy
    public void stopHeartbeat() {
        heartbeatExecutor.shutdownNow();
    }

    public void markRequest(String path) {
        requestCount.incrementAndGet();
        lastRequestPath.set(path == null ? "" : path);
        lastRequestAt.set(System.currentTimeMillis());
    }

    public Map<String, Object> latestResponse() {
        latestCount.incrementAndGet();
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("ok", true);
        res.put("data", latestData.get());
        return res;
    }

    public Map<String, Object> debugResponse() {
        Map<String, Object> debug = new LinkedHashMap<>();
        debug.put("requestCount", requestCount.get());
        debug.put("ingestCount", ingestCount.get());
        debug.put("latestCount", latestCount.get());
        debug.put("eventsOpenCount", eventsOpenCount.get());
        debug.put("eventsCloseCount", eventsCloseCount.get());
        debug.put("lastRequestPath", lastRequestPath.get());
        debug.put("lastRequestAt", lastRequestAt.get());
        debug.put("lastIngestAt", lastIngestAt.get());
        debug.put("sseClientCount", sseClients.size());

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("ok", true);
        res.put("debug", debug);
        res.put("data", latestData.get());
        return res;
    }

    public IngestResult ingest(Map<String, String> queryParams) {
        LinkedHashMap<String, String> rawQuery = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : queryParams.entrySet()) {
            rawQuery.put(entry.getKey(), entry.getValue());
        }

        Integer heartRate = parseRequiredNonNegativeInt(queryParams.get("heartRate"));
        if (heartRate == null) {
            return IngestResult.error("Invalid heartRate");
        }

        int steps = parseNonNegativeInt(queryParams.get("steps"));
        int calories = parseNonNegativeInt(queryParams.get("calories"));
        int distanceCm = parseNonNegativeInt(queryParams.get("distanceCm"));

        String device = safeTrim(queryParams.get("device"));
        if (device.isEmpty()) {
            device = "Unknown";
        }

        Long timestamp = parsePositiveLong(queryParams.get("timestamp"));
        if (timestamp == null) {
            timestamp = System.currentTimeMillis() / 1000;
        }

        long receivedAt = System.currentTimeMillis();
        HeartStreamData next = HeartStreamData.builder()
                .heartRate(heartRate)
                .steps(steps)
                .calories(calories)
                .distanceCm(distanceCm)
                .device(device)
                .timestamp(timestamp)
                .receivedAt(receivedAt)
                .rawQuery(rawQuery)
                .build();

        latestData.set(next);
        ingestCount.incrementAndGet();
        lastIngestAt.set(receivedAt);

        log.info("[INGEST] heartRate={} steps={} calories={} distanceCm={} device={} timestamp={} receivedAt={}",
                next.getHeartRate(), next.getSteps(), next.getCalories(), next.getDistanceCm(),
                next.getDevice(), next.getTimestamp(), next.getReceivedAt());

        broadcastUpdate(next);
        return IngestResult.success(next);
    }

    public SseEmitter openEvents() {
        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        sseClients.add(emitter);
        eventsOpenCount.incrementAndGet();

        emitter.onCompletion(() -> removeEmitter(emitter));
        emitter.onTimeout(() -> removeEmitter(emitter));
        emitter.onError((ex) -> removeEmitter(emitter));

        HeartStreamData current = latestData.get();
        try {
            emitter.send(SseEmitter.event()
                    .name("heart-rate")
                    .data(current, MediaType.APPLICATION_JSON));
            emitter.send(current, MediaType.APPLICATION_JSON);
        } catch (IOException ex) {
            removeEmitter(emitter);
        }

        return emitter;
    }

    private void broadcastUpdate(HeartStreamData payload) {
        for (SseEmitter emitter : sseClients) {
            try {
                emitter.send(SseEmitter.event()
                        .name("heart-rate")
                        .data(payload, MediaType.APPLICATION_JSON));
                emitter.send(payload, MediaType.APPLICATION_JSON);
            } catch (IOException ex) {
                removeEmitter(emitter);
            }
        }
    }

    private void broadcastPing() {
        for (SseEmitter emitter : sseClients) {
            try {
                emitter.send(SseEmitter.event()
                        .name("ping")
                        .data(System.currentTimeMillis()));
            } catch (IOException ex) {
                removeEmitter(emitter);
            }
        }
    }

    private void removeEmitter(SseEmitter emitter) {
        if (sseClients.remove(emitter)) {
            eventsCloseCount.incrementAndGet();
        }
        try {
            emitter.complete();
        } catch (Exception ignored) {
        }
    }

    private Integer parseRequiredNonNegativeInt(String value) {
        if (value == null) {
            return null;
        }
        try {
            double number = Double.parseDouble(value);
            if (!Double.isFinite(number) || number < 0) {
                return null;
            }
            return (int) Math.floor(number);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private int parseNonNegativeInt(String value) {
        if (value == null) {
            return 0;
        }
        try {
            double number = Double.parseDouble(value);
            if (!Double.isFinite(number) || number < 0) {
                return 0;
            }
            return (int) Math.floor(number);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private Long parsePositiveLong(String value) {
        if (value == null) {
            return null;
        }
        try {
            double number = Double.parseDouble(value);
            if (!Double.isFinite(number) || number <= 0) {
                return null;
            }
            return (long) Math.floor(number);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }

    public record IngestResult(boolean ok, String error, HeartStreamData data) {
        public static IngestResult success(HeartStreamData data) {
            return new IngestResult(true, null, data);
        }

        public static IngestResult error(String error) {
            return new IngestResult(false, error, null);
        }
    }
}

