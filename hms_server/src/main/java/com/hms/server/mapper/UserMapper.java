package com.hms.server.mapper;

import com.hms.pojo.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 用户 Mapper
 */
@Mapper
public interface UserMapper {

    User selectByUsername(@Param("username") String username);

    User selectByUserId(@Param("userId") Integer userId);

    User selectByIdCard(@Param("idCard") String idCard);

    int insert(User user);

    int updateById(User user);

    int updatePassword(@Param("userId") Integer userId, @Param("password") String password);

    int updateRoleAndStatus(
            @Param("userId") Integer userId,
            @Param("role") Integer role,
            @Param("status") Integer status
    );

    List<User> selectNormalUserListByKeyword(@Param("keyword") String keyword);

    int updateStatus(@Param("userId") Integer userId, @Param("status") Integer status);
}
