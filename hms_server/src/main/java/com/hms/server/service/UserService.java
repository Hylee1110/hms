package com.hms.server.service;

import com.hms.common.constants.MessageConstants;
import com.hms.pojo.entity.User;
import com.hms.server.dto.auth.LoginRequest;
import com.hms.server.dto.auth.LoginResult;
import com.hms.server.dto.auth.LoginUserInfo;
import com.hms.server.dto.auth.RegisterRequest;
import com.hms.server.dto.user.UpdateProfileRequest;
import com.hms.server.dto.user.UserProfileVO;
import com.hms.server.mapper.UserMapper;
import com.hms.server.util.IdCardUtil;
import com.hms.server.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 用户服务：注册、登录、个人信息、修改密码
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    private static String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 not available", e);
        }
    }

    /**
     * 注册：校验用户名唯一，MD5 存密码，根据身份证计算年龄性别
     */
    @Transactional(rollbackFor = Exception.class)
    public UserProfileVO register(RegisterRequest req) {
        User exist = userMapper.selectByUsername(req.getUsername());
        if (exist != null) {
            throw new BusinessException(409, MessageConstants.USERNAME_EXISTS);
        }
        if (req.getIdCard() != null && !req.getIdCard().isBlank()) {
            User byIdCard = userMapper.selectByIdCard(req.getIdCard().trim());
            if (byIdCard != null) {
                throw new BusinessException(409, MessageConstants.ID_CARD_EXISTS);
            }
        }
        User user = new User();
        user.setUsername(req.getUsername().trim());
        user.setPassword(md5(req.getPassword()));
        // 填入真实姓名、身份证（输入值）
        user.setRealName(req.getRealName() != null && !req.getRealName().isBlank() ? req.getRealName().trim() : null);
        String idCard = req.getIdCard() != null && !req.getIdCard().isBlank() ? req.getIdCard().trim() : null;
        user.setIdCard(idCard);
        // 根据身份证号填入年龄、性别
        if (idCard != null) {
            user.setAge(IdCardUtil.calcAge(idCard));
            user.setGender(IdCardUtil.parseGender(idCard));
        }
        // 注册时间：当前时间
        user.setRegisterTime(LocalDateTime.now());
        userMapper.insert(user);
        return toProfileVO(user, true);
    }

    /**
     * 登录：校验密码，返回 JWT 和用户简要信息
     */
    public LoginResult login(LoginRequest req) {
        User user = userMapper.selectByUsername(req.getUsername().trim());
        if (user == null || !Objects.equals(user.getPassword(), md5(req.getPassword()))) {
            throw new BusinessException(401, MessageConstants.USERNAME_OR_PASSWORD_ERROR);
        }
        String token = jwtUtil.generateToken(user.getUserId());
        return LoginResult.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(jwtUtil.getExpireSeconds())
                .user(LoginUserInfo.builder()
                        .userId(user.getUserId())
                        .username(user.getUsername())
                        .build())
                .build();
    }

    /**
     * 获取当前用户个人信息（需认证）
     */
    public UserProfileVO getProfile(Integer userId) {
        User user = userMapper.selectByUserId(userId);
        if (user == null) {
            throw new BusinessException(404, MessageConstants.USER_NOT_FOUND);
        }
        return toProfileVO(user, true);
    }

    /**
     * 修改个人信息（需认证），身份证修改后重新计算年龄性别
     */
    @Transactional(rollbackFor = Exception.class)
    public UserProfileVO updateProfile(Integer userId, UpdateProfileRequest req) {
        if ((req.getRealName() == null || req.getRealName().isBlank())
                && (req.getIdCard() == null || req.getIdCard().isBlank())) {
            throw new BusinessException(400, MessageConstants.AT_LEAST_ONE_FIELD);
        }
        User user = userMapper.selectByUserId(userId);
        if (user == null) {
            throw new BusinessException(404, MessageConstants.USER_NOT_FOUND);
        }
        if (req.getRealName() != null && !req.getRealName().isBlank()) {
            user.setRealName(req.getRealName().trim());
        }
        if (req.getIdCard() != null && !req.getIdCard().isBlank()) {
            user.setIdCard(req.getIdCard().trim());
            user.setAge(IdCardUtil.calcAge(user.getIdCard()));
            user.setGender(IdCardUtil.parseGender(user.getIdCard()));
        }
        userMapper.updateById(user);
        user = userMapper.selectByUserId(userId);
        return toProfileVO(user, false);
    }

    /**
     * 修改密码（需认证）
     */
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Integer userId, String oldPassword, String newPassword) {
        if (oldPassword.equals(newPassword)) {
            throw new BusinessException(400, MessageConstants.NEW_PASSWORD_SAME_AS_OLD);
        }
        User user = userMapper.selectByUserId(userId);
        if (user == null) {
            throw new BusinessException(404, MessageConstants.USER_NOT_FOUND);
        }
        if (!Objects.equals(user.getPassword(), md5(oldPassword))) {
            throw new BusinessException(422, MessageConstants.OLD_PASSWORD_ERROR);
        }
        userMapper.updatePassword(userId, md5(newPassword));
    }

    private UserProfileVO toProfileVO(User user, boolean includeRegisterTime) {
        String idCardMasked = user.getIdCard() != null ? IdCardUtil.mask(user.getIdCard()) : null;
        String genderText = user.getGender() == null ? null : (user.getGender() == 1 ? "男" : "女");
        UserProfileVO vo = UserProfileVO.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .idCard(idCardMasked)
                .age(user.getAge())
                .gender(user.getGender())
                .genderText(genderText)
                .updateTime(user.getUpdateTime())
                .build();
        if (includeRegisterTime) {
            vo.setRegisterTime(user.getRegisterTime());
        }
        return vo;
    }

    /** 业务异常（带 HTTP 业务码） */
    public static class BusinessException extends RuntimeException {
        private final int code;

        public BusinessException(int code, String message) {
            super(message);
            this.code = code;
        }

        public int getCode() {
            return code;
        }
    }
}
