package com.hms.server.mapper;

import com.hms.pojo.entity.Sample;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 示例 Mapper
 */
@Mapper
public interface SampleMapper {

    Sample selectById(@Param("id") Long id);
}
