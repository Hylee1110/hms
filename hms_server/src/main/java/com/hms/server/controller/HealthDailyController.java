package com.hms.server.controller;

import com.hms.common.constants.MessageConstants;
import com.hms.common.result.Result;
import com.hms.server.dto.health.HealthDailyVO;
import com.hms.server.filter.JwtAuthFilter;
import com.hms.server.service.HealthDailyService;
import com.hms.server.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/users")
@RequiredArgsConstructor
public class HealthDailyController {

    private final HealthDailyService healthDailyService;

    private Integer requireSelfUserId(HttpServletRequest request, Integer pathUserId) {
        Integer currentUserId = (Integer) request.getAttribute(JwtAuthFilter.ATTR_USER_ID);
        if (currentUserId == null) {
            throw new UserService.BusinessException(401, MessageConstants.UNAUTHORIZED);
        }
        if (!pathUserId.equals(currentUserId)) {
            throw new UserService.BusinessException(403, "No permission to access this user data");
        }
        return pathUserId;
    }

    @GetMapping("/{userId}/health-daily/today")
    public Result<HealthDailyVO> today(
            HttpServletRequest request,
            @PathVariable("userId") Integer userId
    ) {
        Integer selfUserId = requireSelfUserId(request, userId);
        HealthDailyVO data = healthDailyService.getTodayByUserId(selfUserId);
        return Result.success("ok", data);
    }

    @GetMapping("/{userId}/health-daily/recent")
    public Result<List<HealthDailyVO>> recent(
            HttpServletRequest request,
            @PathVariable("userId") Integer userId,
            @RequestParam(value = "days", required = false) Integer days
    ) {
        Integer selfUserId = requireSelfUserId(request, userId);
        List<HealthDailyVO> data = healthDailyService.listRecentByUserId(selfUserId, days);
        return Result.success("ok", data);
    }
}
