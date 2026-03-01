package com.hms.pojo.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * User entity (users table).
 */
@Data
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer userId;
    private String username;
    private String password;
    /** 0: normal user, 1: admin */
    private Integer role;
    /** 0: normal, 1: abnormal, 2: disabled */
    private Integer status;
    private String realName;
    private String idCard;
    private Integer age;
    /** 0: female, 1: male */
    private Integer gender;
    private LocalDateTime registerTime;
    private LocalDateTime updateTime;
}
