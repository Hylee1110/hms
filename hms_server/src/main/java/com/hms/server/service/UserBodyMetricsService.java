package com.hms.server.service;

import com.hms.common.constants.MessageConstants;
import com.hms.pojo.entity.UserBodyMetrics;
import com.hms.server.dto.body.BodyMetricsVO;
import com.hms.server.dto.body.CreateBodyMetricsRequest;
import com.hms.server.dto.body.UpdateBodyMetricsRequest;
import com.hms.server.mapper.UserBodyMetricsMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 用户基础身体指标服务
 */
@Service
@RequiredArgsConstructor
public class UserBodyMetricsService {

    private final UserBodyMetricsMapper metricsMapper;
    private final UserService userService;

    public BodyMetricsVO getByUserId(Long userId) {
        UserBodyMetrics metrics = metricsMapper.selectByUserId(userId);
        if (metrics == null) {
            return null;
        }
        return toVO(metrics);
    }

    @Transactional(rollbackFor = Exception.class)
    public BodyMetricsVO create(Long userId, CreateBodyMetricsRequest req) {
        userService.assertUserCanModify(userId.intValue());
        UserBodyMetrics exist = metricsMapper.selectByUserId(userId);
        if (exist != null) {
            throw new UserService.BusinessException(409, MessageConstants.BODY_METRICS_EXISTS);
        }
        UserBodyMetrics metrics = new UserBodyMetrics();
        metrics.setUserId(userId);
        metrics.setHeight(req.getHeight());
        metrics.setWeight(req.getWeight());
        fillCalculatedFields(metrics);
        metricsMapper.insert(metrics);
        return toVO(metricsMapper.selectByUserId(userId));
    }

    @Transactional(rollbackFor = Exception.class)
    public BodyMetricsVO update(Long userId, UpdateBodyMetricsRequest req) {
        userService.assertUserCanModify(userId.intValue());
        if (req.getHeight() == null && req.getWeight() == null) {
            throw new UserService.BusinessException(400, MessageConstants.AT_LEAST_ONE_FIELD);
        }
        UserBodyMetrics metrics = metricsMapper.selectByUserId(userId);
        if (metrics == null) {
            throw new UserService.BusinessException(404, MessageConstants.BODY_METRICS_NOT_FOUND);
        }
        if (req.getHeight() != null) {
            metrics.setHeight(req.getHeight());
        }
        if (req.getWeight() != null) {
            metrics.setWeight(req.getWeight());
        }
        fillCalculatedFields(metrics);
        metricsMapper.updateByUserId(metrics);
        return toVO(metricsMapper.selectByUserId(userId));
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId) {
        userService.assertUserCanModify(userId.intValue());
        UserBodyMetrics metrics = metricsMapper.selectByUserId(userId);
        if (metrics == null) {
            throw new UserService.BusinessException(404, MessageConstants.BODY_METRICS_NOT_FOUND);
        }
        metricsMapper.deleteByUserId(userId);
    }

    private void fillCalculatedFields(UserBodyMetrics metrics) {
        BigDecimal heightCm = metrics.getHeight();
        BigDecimal weightKg = metrics.getWeight();
        if (heightCm == null || weightKg == null) {
            return;
        }
        // 身高 cm -> m
        BigDecimal heightM = heightCm.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        // BMI = 体重(kg) / (身高(m)^2)
        BigDecimal bmi = weightKg.divide(heightM.multiply(heightM), 2, RoundingMode.HALF_UP);
        // 标准体重 = 身高(cm) - 105
        BigDecimal standardWeight = heightCm.subtract(BigDecimal.valueOf(105)).setScale(2, RoundingMode.HALF_UP);
        metrics.setBmi(bmi);
        metrics.setStandardWeight(standardWeight);
    }

    private BodyMetricsVO toVO(UserBodyMetrics metrics) {
        return BodyMetricsVO.builder()
                .id(metrics.getId())
                .userId(metrics.getUserId())
                .height(metrics.getHeight())
                .weight(metrics.getWeight())
                .bmi(metrics.getBmi())
                .standardWeight(metrics.getStandardWeight())
                .createdAt(metrics.getCreatedAt())
                .updatedAt(metrics.getUpdatedAt())
                .build();
    }
}

