package com.levionyx.vitalis.mapper;

import com.levionyx.vitalis.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * User 表的 MyBatis 映射器。
 *
 * <p>SQL 在 resources/mapper/UserMapper.xml 中定义。
 * 当前注册和登录阶段只需要 4 个方法,后续如需分页 / 复杂查询再补。
 */
@Mapper
public interface UserMapper {

    /** 按主键查 */
    User findById(@Param("id") String id);

    /** 按昵称查(注册时查重、登录时定位用户) */
    User findByNickname(@Param("nickname") String nickname);

    /** 插入(字段非空插入,id 由调用方生成) */
    int insert(User user);

    /** 改昵称 / 头像(密码单独走 updatePassword) */
    int updateProfile(User user);

    /** 改密码(单字段) */
    int updatePassword(@Param("id") String id, @Param("passwordHash") String passwordHash);

    /** 按主键删(级联清理由 FK ON DELETE CASCADE 自动处理) */
    int deleteById(@Param("id") String id);
}
