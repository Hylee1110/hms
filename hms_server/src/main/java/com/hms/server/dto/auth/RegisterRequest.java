package com.hms.server.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户注册请求（API 使用 snake_case：real_name、id_card）
 */
@Data
public class RegisterRequest {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 4, max = 32, message = "用户名4-32位")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能包含字母、数字、下划线")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码6-20位")
    private String password;

    @Size(min = 2, max = 50, message = "真实姓名2-50位")
    @JsonProperty("real_name")
    private String realName;

    @Pattern(regexp = "^\\d{17}[0-9Xx]$|^$", message = "身份证号必须为18位")
    @JsonProperty("id_card")
    private String idCard;
}
