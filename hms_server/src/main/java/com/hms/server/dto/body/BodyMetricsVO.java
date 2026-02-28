package com.hms.server.dto.body;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 身体指标返回视图（字段命名与 API 文档保持一致）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BodyMetricsVO {

    private Long id;

    @JsonProperty("userId")
    private Long userId;

    private BigDecimal height;

    private BigDecimal weight;

    private BigDecimal bmi;

    @JsonProperty("standardWeight")
    private BigDecimal standardWeight;

    @JsonProperty("createdAt")
    private LocalDateTime createdAt;

    @JsonProperty("updatedAt")
    private LocalDateTime updatedAt;
}

