package com.hms.server.dto.body;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 新增身体指标请求
 */
@Data
public class CreateBodyMetricsRequest {

    @NotNull(message = "身高不能为空")
    @DecimalMin(value = "50.00", message = "身高不能小于50cm")
    @DecimalMax(value = "300.00", message = "身高不能大于300cm")
    private BigDecimal height;

    @NotNull(message = "体重不能为空")
    @DecimalMin(value = "20.00", message = "体重不能小于20kg")
    @DecimalMax(value = "500.00", message = "体重不能大于500kg")
    private BigDecimal weight;
}

