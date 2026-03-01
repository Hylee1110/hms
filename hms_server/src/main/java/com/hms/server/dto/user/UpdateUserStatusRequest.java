package com.hms.server.dto.user;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateUserStatusRequest {

    @NotNull(message = "status不能为空")
    @Min(value = 0, message = "status最小值为0")
    @Max(value = 2, message = "status最大值为2")
    private Integer status;
}
