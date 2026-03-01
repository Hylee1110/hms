package com.hms.server.controller;

import com.hms.common.constants.MessageConstants;
import com.hms.common.result.Result;
import com.hms.server.dto.user.ChangePasswordRequest;
import com.hms.server.dto.user.UpdateProfileRequest;
import com.hms.server.dto.user.UpdateUserStatusRequest;
import com.hms.server.dto.user.UserAdminVO;
import com.hms.server.dto.user.UserProfileVO;
import com.hms.server.filter.JwtAuthFilter;
import com.hms.server.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    private static Integer requireUserId(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute(JwtAuthFilter.ATTR_USER_ID);
        if (userId == null) {
            throw new UserService.BusinessException(401, MessageConstants.UNAUTHORIZED);
        }
        return userId;
    }

    @GetMapping("/profile")
    public Result<UserProfileVO> getProfile(HttpServletRequest request) {
        Integer userId = requireUserId(request);
        UserProfileVO vo = userService.getProfile(userId);
        return Result.success(MessageConstants.PROFILE_GET_SUCCESS, vo);
    }

    @PutMapping("/profile")
    public Result<UserProfileVO> updateProfile(
            HttpServletRequest request,
            @Valid @RequestBody UpdateProfileRequest req
    ) {
        Integer userId = requireUserId(request);
        UserProfileVO vo = userService.updateProfile(userId, req);
        return Result.success(MessageConstants.PROFILE_UPDATE_SUCCESS, vo);
    }

    @PutMapping("/password")
    public Result<Void> changePassword(
            HttpServletRequest request,
            @Valid @RequestBody ChangePasswordRequest req
    ) {
        Integer userId = requireUserId(request);
        userService.changePassword(userId, req.getOldPassword(), req.getNewPassword());
        return Result.success(MessageConstants.PASSWORD_CHANGE_SUCCESS, null);
    }

    @GetMapping("/admin/list")
    public Result<List<UserAdminVO>> adminListUsers(
            HttpServletRequest request,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "username", required = false) String username
    ) {
        Integer userId = requireUserId(request);
        String safeKeyword = keyword;
        if ((safeKeyword == null || safeKeyword.isBlank()) && username != null && !username.isBlank()) {
            safeKeyword = username;
        }
        List<UserAdminVO> users = userService.adminListUsers(userId, safeKeyword);
        return Result.success(MessageConstants.PROFILE_GET_SUCCESS, users);
    }

    @PutMapping("/admin/{targetUserId}/status")
    public Result<Void> adminUpdateUserStatus(
            HttpServletRequest request,
            @PathVariable Integer targetUserId,
            @Valid @RequestBody UpdateUserStatusRequest req
    ) {
        Integer userId = requireUserId(request);
        userService.adminUpdateUserStatus(userId, targetUserId, req.getStatus());
        return Result.success(MessageConstants.PROFILE_UPDATE_SUCCESS, null);
    }
}
