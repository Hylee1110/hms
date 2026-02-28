package com.hms.pojo.entity;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户基础身体指标（对应表 user_body_metrics）
 */
@Data
public class UserBodyMetrics implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 身高（cm） */
    private BigDecimal height;
    /** 体重（kg） */
    private BigDecimal weight;
    /** BMI 指数 */
    private BigDecimal bmi;
    /** 标准体重（kg） */
    private BigDecimal standardWeight;
    /** 创建时间 */
    private LocalDateTime createdAt;
    /** 更新时间 */
    private LocalDateTime updatedAt;
}

