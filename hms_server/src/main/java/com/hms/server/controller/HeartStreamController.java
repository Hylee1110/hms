package com.hms.server.controller;

import com.hms.server.service.HeartStreamService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/stream")
@RequiredArgsConstructor
public class HeartStreamController {

    private final HeartStreamService heartStreamService;

    @GetMapping(params = "!heartRate")
    public Map<String, Object> streamInfo(HttpServletRequest request) {
        heartStreamService.markRequest(request.getRequestURI());
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("ok", true);
        info.put("message", "Heart stream server is running");
        return info;
    }

    @GetMapping(params = "heartRate")
    public ResponseEntity<?> ingestCompat(
            HttpServletRequest request,
            @RequestParam Map<String, String> queryParams
    ) {
        return doIngest(request, queryParams);
    }

    @GetMapping("/ingest")
    public ResponseEntity<?> ingest(
            HttpServletRequest request,
            @RequestParam Map<String, String> queryParams
    ) {
        return doIngest(request, queryParams);
    }

    @GetMapping("/latest")
    public Map<String, Object> latest(HttpServletRequest request) {
        heartStreamService.markRequest(request.getRequestURI());
        return heartStreamService.latestResponse();
    }

    @GetMapping("/debug/state")
    public Map<String, Object> debugState(HttpServletRequest request) {
        heartStreamService.markRequest(request.getRequestURI());
        return heartStreamService.debugResponse();
    }

    @GetMapping(value = "/events", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter events(HttpServletRequest request) {
        heartStreamService.markRequest(request.getRequestURI());
        return heartStreamService.openEvents();
    }

    private ResponseEntity<?> doIngest(
            HttpServletRequest request,
            Map<String, String> queryParams
    ) {
        heartStreamService.markRequest(request.getRequestURI());
        HeartStreamService.IngestResult result = heartStreamService.ingest(queryParams);
        if (!result.ok()) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("ok", false);
            error.put("error", result.error());
            return ResponseEntity.badRequest().body(error);
        }
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_PLAIN)
                .body("ok");
    }
}
