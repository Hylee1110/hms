package com.hms.server.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改个人信息请求（API 使用 snake_case：real_name、id_card）
 */
@Data
public class UpdateProfileRequest {

    @Size(min = 2, max = 50, message = "真实姓名2-50位")
    @JsonProperty("real_name")
    private String realName;

    @Pattern(regexp = "^\\d{17}[0-9Xx]$|^$", message = "身份证号必须为18位")
    @JsonProperty("id_card")
    private String idCard;
}
