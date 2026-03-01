package com.hms.server.service;

import com.hms.pojo.entity.User;
import com.hms.server.dto.auth.RegisterRequest;
import com.hms.server.dto.user.UserAdminVO;
import com.hms.server.dto.user.UserProfileVO;
import com.hms.server.mapper.UserMapper;
import com.hms.server.util.PasswordUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.url=jdbc:h2:mem:hms_test;DB_CLOSE_DELAY=-1;MODE=MySQL;DATABASE_TO_LOWER=true",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.sql.init.mode=always",
        "spring.sql.init.schema-locations=classpath:sql/users.sql,classpath:sql/user_body_metrics.sql",
        "mybatis.configuration.log-impl=org.apache.ibatis.logging.nologging.NoLoggingImpl"
})
@Transactional
class UserServiceIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @Test
    void profileShouldContainRoleAndStatusForNormalUser() {
        Integer userId = registerNormalUser("profile_user_001", "Alice");

        UserProfileVO profile = userService.getProfile(userId);

        assertNotNull(profile);
        assertEquals(UserService.ROLE_NORMAL_USER, profile.getRole());
        assertEquals(UserService.STATUS_NORMAL, profile.getStatus());
        assertNotNull(profile.getRoleText());
        assertNotNull(profile.getStatusText());
    }

    @Test
    void adminCanFuzzySearchNormalUsersAndUpdateStatus() {
        Integer adminId = ensureAdmin();
        Integer targetUserId = registerNormalUser("fuzzy_user_001", "ZhangSan");
        registerNormalUser("fuzzy_user_002", "LiSi");

        List<UserAdminVO> users = userService.adminListUsers(adminId, "Zhang");
        assertFalse(users.isEmpty());
        assertTrue(users.stream().anyMatch(u -> Objects.equals(u.getUserId(), targetUserId)));
        assertTrue(users.stream().noneMatch(u -> Objects.equals(u.getRole(), UserService.ROLE_ADMIN)));

        userService.adminUpdateUserStatus(adminId, targetUserId, UserService.STATUS_DISABLED);
        User updated = userMapper.selectByUserId(targetUserId);
        assertNotNull(updated);
        assertEquals(UserService.STATUS_DISABLED, updated.getStatus());

        assertThrows(
                UserService.BusinessException.class,
                () -> userService.adminUpdateUserStatus(adminId, adminId, UserService.STATUS_DISABLED)
        );
    }

    private Integer registerNormalUser(String username, String realName) {
        RegisterRequest req = new RegisterRequest();
        req.setUsername(username);
        req.setPassword("123456");
        req.setRealName(realName);
        UserProfileVO profile = userService.register(req);
        return profile.getUserId();
    }

    private Integer ensureAdmin() {
        User admin = userMapper.selectByUsername("admin");
        if (admin != null) {
            return admin.getUserId();
        }
        User initAdmin = new User();
        initAdmin.setUsername("admin");
        initAdmin.setPassword(PasswordUtil.md5("123456"));
        initAdmin.setRole(UserService.ROLE_ADMIN);
        initAdmin.setStatus(UserService.STATUS_NORMAL);
        initAdmin.setRegisterTime(LocalDateTime.now());
        userMapper.insert(initAdmin);
        return initAdmin.getUserId();
    }
}
