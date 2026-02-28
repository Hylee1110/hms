package com.hms.server.mapper;

import com.hms.pojo.entity.UserBodyMetrics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户基础身体指标 Mapper
 */
@Mapper
public interface UserBodyMetricsMapper {

    UserBodyMetrics selectByUserId(@Param("userId") Long userId);

    int insert(UserBodyMetrics metrics);

    int updateByUserId(UserBodyMetrics metrics);

    int deleteByUserId(@Param("userId") Long userId);
}

