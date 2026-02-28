package com.hms.common.constants;

/**
 * 提示信息常量，供各模块统一引用
 */
public final class MessageConstants {

    private MessageConstants() {}

    // ---------- 认证 / 用户成功提示 ----------
    /** 注册成功 */
    public static final String REGISTER_SUCCESS = "注册成功";
    /** 登录成功 */
    public static final String LOGIN_SUCCESS = "登录成功";
    /** 注销成功 */
    public static final String LOGOUT_SUCCESS = "注销成功";
    /** 获取成功 */
    public static final String PROFILE_GET_SUCCESS = "获取成功";
    /** 更新成功 */
    public static final String PROFILE_UPDATE_SUCCESS = "更新成功";
    /** 密码修改成功，请重新登录 */
    public static final String PASSWORD_CHANGE_SUCCESS = "密码修改成功，请重新登录";

    // ---------- 业务错误提示 ----------
    /** 用户名已存在 */
    public static final String USERNAME_EXISTS = "用户名已存在";
    /** 身份证号已存在 */
    public static final String ID_CARD_EXISTS = "身份证号已存在";
    /** 用户名或密码错误 */
    public static final String USERNAME_OR_PASSWORD_ERROR = "用户名或密码错误";
    /** 用户不存在 */
    public static final String USER_NOT_FOUND = "用户不存在";
    /** 至少提供一个字段 */
    public static final String AT_LEAST_ONE_FIELD = "至少提供一个字段";
    /** 新密码不能与原密码相同 */
    public static final String NEW_PASSWORD_SAME_AS_OLD = "新密码不能与原密码相同";
    /** 原密码错误 */
    public static final String OLD_PASSWORD_ERROR = "原密码错误";
    /** 未授权/Token无效 */
    public static final String UNAUTHORIZED = "未授权/Token无效";

    // ---------- 参数校验默认提示 ----------
    /** 参数校验失败 */
    public static final String VALIDATION_FAILED = "参数校验失败";
    /** 参数错误 */
    public static final String PARAM_ERROR = "参数错误";

    // ---------- 身体指标模块 ----------
    /** 查询成功 */
    public static final String BODY_METRICS_QUERY_SUCCESS = "查询成功";
    /** 新增成功 */
    public static final String BODY_METRICS_CREATE_SUCCESS = "新增成功";
    /** 修改成功 */
    public static final String BODY_METRICS_UPDATE_SUCCESS = "修改成功";
    /** 删除成功 */
    public static final String BODY_METRICS_DELETE_SUCCESS = "删除成功";
    /** 数据不存在 */
    public static final String BODY_METRICS_NOT_FOUND = "该用户身体指标数据不存在";
    /** 数据已存在 */
    public static final String BODY_METRICS_EXISTS = "该用户身体指标数据已存在，请勿重复添加";
}
