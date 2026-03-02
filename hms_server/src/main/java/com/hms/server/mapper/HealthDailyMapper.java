package com.hms.server.mapper;

import com.hms.pojo.entity.HealthDaily;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface HealthDailyMapper {

    HealthDaily selectByUserAndDate(@Param("userId") Integer userId, @Param("recordDate") LocalDate recordDate);

    List<HealthDaily> selectRecentByUserId(@Param("userId") Integer userId, @Param("limit") Integer limit);

    int insert(HealthDaily healthDaily);

    int updateByUserAndDate(HealthDaily healthDaily);
}
