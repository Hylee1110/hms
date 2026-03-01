package com.hms.server.service;

import com.hms.common.constants.MessageConstants;
import com.hms.pojo.entity.User;
import com.hms.server.dto.auth.LoginRequest;
import com.hms.server.dto.auth.LoginResult;
import com.hms.server.dto.auth.LoginUserInfo;
import com.hms.server.dto.auth.RegisterRequest;
import com.hms.server.dto.user.UpdateProfileRequest;
import com.hms.server.dto.user.UserAdminVO;
import com.hms.server.dto.user.UserProfileVO;
import com.hms.server.mapper.UserMapper;
import com.hms.server.util.IdCardUtil;
import com.hms.server.util.JwtUtil;
import com.hms.server.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * User service for registration, login and profile operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    public static final int ROLE_NORMAL_USER = 0;
    public static final int ROLE_ADMIN = 1;

    public static final int STATUS_NORMAL = 0;
    public static final int STATUS_ABNORMAL = 1;
    public static final int STATUS_DISABLED = 2;

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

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
        user.setPassword(PasswordUtil.md5(req.getPassword()));
        user.setRole(ROLE_NORMAL_USER);
        user.setStatus(STATUS_NORMAL);

        user.setRealName(req.getRealName() != null && !req.getRealName().isBlank() ? req.getRealName().trim() : null);
        String idCard = req.getIdCard() != null && !req.getIdCard().isBlank() ? req.getIdCard().trim() : null;
        user.setIdCard(idCard);
        if (idCard != null) {
            user.setAge(IdCardUtil.calcAge(idCard));
            user.setGender(IdCardUtil.parseGender(idCard));
        }

        user.setRegisterTime(LocalDateTime.now());
        userMapper.insert(user);
        return toProfileVO(user, true);
    }

    public LoginResult login(LoginRequest req) {
        User user = userMapper.selectByUsername(req.getUsername().trim());
        if (user == null || !Objects.equals(user.getPassword(), PasswordUtil.md5(req.getPassword()))) {
            throw new BusinessException(401, MessageConstants.USERNAME_OR_PASSWORD_ERROR);
        }

        Integer status = user.getStatus();
        if (Objects.equals(status, STATUS_DISABLED)) {
            throw new BusinessException(403, MessageConstants.ACCOUNT_DISABLED);
        }
        if (!Objects.equals(status, STATUS_NORMAL) && !Objects.equals(status, STATUS_ABNORMAL)) {
            throw new BusinessException(403, MessageConstants.ACCOUNT_STATUS_INVALID);
        }

        String token = jwtUtil.generateToken(user.getUserId());
        return LoginResult.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(jwtUtil.getExpireSeconds())
                .user(toLoginUserInfo(user))
                .build();
    }

    public UserProfileVO getProfile(Integer userId) {
        User user = requireUser(userId);
        return toProfileVO(user, true);
    }

    @Transactional(rollbackFor = Exception.class)
    public UserProfileVO updateProfile(Integer userId, UpdateProfileRequest req) {
        if ((req.getRealName() == null || req.getRealName().isBlank())
                && (req.getIdCard() == null || req.getIdCard().isBlank())) {
            throw new BusinessException(400, MessageConstants.AT_LEAST_ONE_FIELD);
        }

        User user = requireUser(userId);
        assertUserCanModify(user);

        if (req.getRealName() != null && !req.getRealName().isBlank()) {
            user.setRealName(req.getRealName().trim());
        }
        if (req.getIdCard() != null && !req.getIdCard().isBlank()) {
            user.setIdCard(req.getIdCard().trim());
            user.setAge(IdCardUtil.calcAge(user.getIdCard()));
            user.setGender(IdCardUtil.parseGender(user.getIdCard()));
        }

        userMapper.updateById(user);
        user = requireUser(userId);
        return toProfileVO(user, false);
    }

    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Integer userId, String oldPassword, String newPassword) {
        if (oldPassword.equals(newPassword)) {
            throw new BusinessException(400, MessageConstants.NEW_PASSWORD_SAME_AS_OLD);
        }

        User user = requireUser(userId);
        assertUserCanModify(user);

        if (!Objects.equals(user.getPassword(), PasswordUtil.md5(oldPassword))) {
            throw new BusinessException(422, MessageConstants.OLD_PASSWORD_ERROR);
        }

        userMapper.updatePassword(userId, PasswordUtil.md5(newPassword));
    }

    public void assertUserCanModify(Integer userId) {
        assertUserCanModify(requireUser(userId));
    }

    public void assertAdmin(Integer userId) {
        User operator = requireUser(userId);
        if (!Objects.equals(operator.getRole(), ROLE_ADMIN)) {
            throw new BusinessException(403, MessageConstants.ADMIN_REQUIRED);
        }
    }

    public List<UserAdminVO> adminListUsers(Integer operatorId, String keyword) {
        assertAdmin(operatorId);
        String safeKeyword = keyword == null ? null : keyword.trim();
        if (safeKeyword != null && safeKeyword.isEmpty()) {
            safeKeyword = null;
        }
        return userMapper.selectNormalUserListByKeyword(safeKeyword)
                .stream()
                .map(this::toAdminVO)
                .toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public void adminUpdateUserStatus(Integer operatorId, Integer targetUserId, Integer status) {
        User operator = requireUser(operatorId);
        if (!Objects.equals(operator.getRole(), ROLE_ADMIN)) {
            throw new BusinessException(403, MessageConstants.ADMIN_REQUIRED);
        }
        assertUserCanModify(operator);
        if (status == null || status < STATUS_NORMAL || status > STATUS_DISABLED) {
            throw new BusinessException(400, MessageConstants.PARAM_ERROR);
        }
        User target = requireUser(targetUserId);
        if (!Objects.equals(target.getRole(), ROLE_NORMAL_USER)) {
            throw new BusinessException(400, "Only normal users can be managed");
        }
        if (Objects.equals(target.getStatus(), status)) {
            return;
        }
        userMapper.updateStatus(targetUserId, status);
    }

    private void assertUserCanModify(User user) {
        if (!Objects.equals(user.getStatus(), STATUS_NORMAL)) {
            throw new BusinessException(403, MessageConstants.ACCOUNT_READ_ONLY);
        }
    }

    private User requireUser(Integer userId) {
        User user = userMapper.selectByUserId(userId);
        if (user == null) {
            throw new BusinessException(404, MessageConstants.USER_NOT_FOUND);
        }
        return user;
    }

    private LoginUserInfo toLoginUserInfo(User user) {
        return LoginUserInfo.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .role(user.getRole())
                .roleText(toRoleText(user.getRole()))
                .status(user.getStatus())
                .statusText(toStatusText(user.getStatus()))
                .build();
    }

    private UserAdminVO toAdminVO(User user) {
        String idCardMasked = user.getIdCard() != null ? IdCardUtil.mask(user.getIdCard()) : null;
        String genderText = user.getGender() == null ? null : (user.getGender() == 1 ? "Male" : "Female");
        return UserAdminVO.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .idCard(idCardMasked)
                .age(user.getAge())
                .gender(user.getGender())
                .genderText(genderText)
                .role(user.getRole())
                .roleText(toRoleText(user.getRole()))
                .status(user.getStatus())
                .statusText(toStatusText(user.getStatus()))
                .registerTime(user.getRegisterTime())
                .updateTime(user.getUpdateTime())
                .build();
    }

    private UserProfileVO toProfileVO(User user, boolean includeRegisterTime) {
        String idCardMasked = user.getIdCard() != null ? IdCardUtil.mask(user.getIdCard()) : null;
        String genderText = user.getGender() == null ? null : (user.getGender() == 1 ? "Male" : "Female");
        UserProfileVO vo = UserProfileVO.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .realName(user.getRealName())
                .idCard(idCardMasked)
                .role(user.getRole())
                .roleText(toRoleText(user.getRole()))
                .status(user.getStatus())
                .statusText(toStatusText(user.getStatus()))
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
    private String toRoleText(Integer role) {
        if (Objects.equals(role, ROLE_ADMIN)) {
            return "Admin";
        }
        return "User";
    }

    private String toStatusText(Integer status) {
        if (Objects.equals(status, STATUS_NORMAL)) {
            return "Normal";
        }
        if (Objects.equals(status, STATUS_ABNORMAL)) {
            return "Abnormal";
        }
        if (Objects.equals(status, STATUS_DISABLED)) {
            return "Disabled";
        }
        return "Unknown";
    }

    /** Business exception with HTTP business code. */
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
