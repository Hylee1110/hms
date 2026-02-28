package com.hms.server.controller;

import com.hms.common.constants.MessageConstants;
import com.hms.common.result.Result;
import com.hms.server.dto.auth.LoginRequest;
import com.hms.server.dto.auth.LoginResult;
import com.hms.server.dto.auth.RegisterRequest;
import com.hms.server.dto.user.UserProfileVO;
import com.hms.server.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * 认证接口：注册、登录、登出
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Result<UserProfileVO> register(@Valid @RequestBody RegisterRequest req) {
        UserProfileVO vo = userService.register(req);
        return Result.created(MessageConstants.REGISTER_SUCCESS, vo);
    }

    @PostMapping("/login")
    public Result<LoginResult> login(@Valid @RequestBody LoginRequest req) {
        LoginResult result = userService.login(req);
        return Result.success(MessageConstants.LOGIN_SUCCESS, result);
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success(MessageConstants.LOGOUT_SUCCESS, null);
    }
}
