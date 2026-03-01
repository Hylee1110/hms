package com.hms.server.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录返回中的用户简要信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginUserInfo {

    @JsonProperty("user_id")
    private Integer userId;

    private String username;

    private Integer role;

    @JsonProperty("role_text")
    private String roleText;

    private Integer status;

    @JsonProperty("status_text")
    private String statusText;
}
