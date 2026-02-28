package com.hms.server.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改密码请求（API 使用 snake_case：old_password、new_password）
 */
@Data
public class ChangePasswordRequest {

    @NotBlank(message = "原密码不能为空")
    @JsonProperty("old_password")
    private String oldPassword;

    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 20, message = "新密码6-20位")
    @JsonProperty("new_password")
    private String newPassword;
}
