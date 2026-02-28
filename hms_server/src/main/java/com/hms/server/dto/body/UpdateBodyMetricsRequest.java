package com.hms.server.dto.body;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 修改身体指标请求（至少提供一个字段）
 */
@Data
public class UpdateBodyMetricsRequest {

    @DecimalMin(value = "50.00", message = "身高不能小于50cm")
    @DecimalMax(value = "300.00", message = "身高不能大于300cm")
    private BigDecimal height;

    @DecimalMin(value = "20.00", message = "体重不能小于20kg")
    @DecimalMax(value = "500.00", message = "体重不能大于500kg")
    private BigDecimal weight;
}

