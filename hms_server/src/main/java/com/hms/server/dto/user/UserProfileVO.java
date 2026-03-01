package com.hms.server.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户个人信息（查看/修改后返回）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileVO {

    @JsonProperty("user_id")
    private Integer userId;

    private String username;

    @JsonProperty("real_name")
    private String realName;

    @JsonProperty("id_card")
    private String idCard;

    private Integer role;

    @JsonProperty("role_text")
    private String roleText;

    private Integer status;

    @JsonProperty("status_text")
    private String statusText;

    private Integer age;
    private Integer gender;

    @JsonProperty("gender_text")
    private String genderText;

    @JsonProperty("register_time")
    private LocalDateTime registerTime;

    @JsonProperty("update_time")
    private LocalDateTime updateTime;
}
