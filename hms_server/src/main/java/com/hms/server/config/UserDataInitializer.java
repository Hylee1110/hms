package com.hms.server.config;

import com.hms.pojo.entity.User;
import com.hms.server.mapper.UserMapper;
import com.hms.server.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Initialize default users when the service starts.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserDataInitializer implements ApplicationRunner {

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_INITIAL_PASSWORD = "123456";
    private static final int ROLE_ADMIN = 1;
    private static final int STATUS_NORMAL = 0;

    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void run(ApplicationArguments args) {
        User admin = userMapper.selectByUsername(ADMIN_USERNAME);
        if (admin == null) {
            User initAdmin = new User();
            initAdmin.setUsername(ADMIN_USERNAME);
            initAdmin.setPassword(PasswordUtil.md5(ADMIN_INITIAL_PASSWORD));
            initAdmin.setRole(ROLE_ADMIN);
            initAdmin.setStatus(STATUS_NORMAL);
            initAdmin.setRegisterTime(LocalDateTime.now());
            userMapper.insert(initAdmin);
            log.info("Initialized default admin account: {}", ADMIN_USERNAME);
            return;
        }

        if (!Objects.equals(admin.getRole(), ROLE_ADMIN) || !Objects.equals(admin.getStatus(), STATUS_NORMAL)) {
            userMapper.updateRoleAndStatus(admin.getUserId(), ROLE_ADMIN, STATUS_NORMAL);
            log.info("Updated existing admin account role/status: {}", ADMIN_USERNAME);
        }
    }
}
