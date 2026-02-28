package com.hms.pojo.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 示例实体（可按业务替换）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class Sample extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 名称 */
    private String name;
    /** 状态：0-禁用 1-启用 */
    private Integer status;
}
