package com.hms.pojo.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体（对应 users 表）
 */
@Data
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Integer userId;
    /** 用户名 */
    private String username;
    /** 密码（MD5） */
    private String password;
    /** 真实姓名 */
    private String realName;
    /** 身份证号 */
    private String idCard;
    /** 年龄（根据身份证计算） */
    private Integer age;
    /** 性别：0女 1男 */
    private Integer gender;
    /** 注册时间 */
    private LocalDateTime registerTime;
    /** 更新时间 */
    private LocalDateTime updateTime;
}
