package com.hms.server.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAdminVO {

    @JsonProperty("user_id")
    private Integer userId;

    private String username;

    @JsonProperty("real_name")
    private String realName;

    @JsonProperty("id_card")
    private String idCard;

    private Integer age;
    private Integer gender;

    @JsonProperty("gender_text")
    private String genderText;

    private Integer role;

    @JsonProperty("role_text")
    private String roleText;

    private Integer status;

    @JsonProperty("status_text")
    private String statusText;

    @JsonProperty("register_time")
    private LocalDateTime registerTime;

    @JsonProperty("update_time")
    private LocalDateTime updateTime;
}
