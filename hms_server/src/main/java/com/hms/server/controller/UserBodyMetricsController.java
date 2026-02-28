package com.hms.server.controller;

import com.hms.common.constants.MessageConstants;
import com.hms.common.result.Result;
import com.hms.server.dto.body.BodyMetricsVO;
import com.hms.server.dto.body.CreateBodyMetricsRequest;
import com.hms.server.dto.body.UpdateBodyMetricsRequest;
import com.hms.server.filter.JwtAuthFilter;
import com.hms.server.service.UserBodyMetricsService;
import com.hms.server.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户基础身体指标接口
 *
 * 路径示例：/api/v1/users/{userId}/body-metrics
 */
@RestController
@RequestMapping("/v1/users")
@RequiredArgsConstructor
public class UserBodyMetricsController {

    private final UserBodyMetricsService bodyMetricsService;

    private Long requireSelfUserId(HttpServletRequest request, Long pathUserId) {
        Integer currentUserId = (Integer) request.getAttribute(JwtAuthFilter.ATTR_USER_ID);
        if (currentUserId == null) {
            throw new UserService.BusinessException(401, MessageConstants.UNAUTHORIZED);
        }
        if (!pathUserId.equals(currentUserId.longValue())) {
            throw new UserService.BusinessException(403, "无权访问其他用户的身体指标数据");
        }
        return pathUserId;
    }

    @GetMapping("/{userId}/body-metrics")
    public Result<BodyMetricsVO> getMetrics(
            HttpServletRequest request,
            @PathVariable("userId") Long userId
    ) {
        requireSelfUserId(request, userId);
        BodyMetricsVO vo = bodyMetricsService.getByUserId(userId);
        if (vo == null) {
            // 未填数据时返回 data = null，前端显示为空
            return Result.success(MessageConstants.BODY_METRICS_NOT_FOUND, null);
        }
        return Result.success(MessageConstants.BODY_METRICS_QUERY_SUCCESS, vo);
    }

    @PostMapping("/{userId}/body-metrics")
    public Result<BodyMetricsVO> createMetrics(
            HttpServletRequest request,
            @PathVariable("userId") Long userId,
            @Valid @RequestBody CreateBodyMetricsRequest req
    ) {
        requireSelfUserId(request, userId);
        BodyMetricsVO vo = bodyMetricsService.create(userId, req);
        return Result.success(MessageConstants.BODY_METRICS_CREATE_SUCCESS, vo);
    }

    @PutMapping("/{userId}/body-metrics")
    public Result<BodyMetricsVO> updateMetrics(
            HttpServletRequest request,
            @PathVariable("userId") Long userId,
            @Valid @RequestBody UpdateBodyMetricsRequest req
    ) {
        requireSelfUserId(request, userId);
        BodyMetricsVO vo = bodyMetricsService.update(userId, req);
        return Result.success(MessageConstants.BODY_METRICS_UPDATE_SUCCESS, vo);
    }

    @DeleteMapping("/{userId}/body-metrics")
    public Result<Void> deleteMetrics(
            HttpServletRequest request,
            @PathVariable("userId") Long userId
    ) {
        requireSelfUserId(request, userId);
        bodyMetricsService.delete(userId);
        return Result.success(MessageConstants.BODY_METRICS_DELETE_SUCCESS, null);
    }
}

