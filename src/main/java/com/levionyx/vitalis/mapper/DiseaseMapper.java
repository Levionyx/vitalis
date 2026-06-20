package com.levionyx.vitalis.mapper;

import com.levionyx.vitalis.entity.Disease;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DiseaseMapper {

    /** 列出当前用户所有病种(按创建时间升序) */
    List<Disease> findByUserId(@Param("userId") String userId);

    /** 按 ID 查(单条) */
    Disease findById(@Param("id") String id);

    /** 按 ID 查,且限定归属用户(防越权) */
    Disease findByIdAndUserId(@Param("id") String id, @Param("userId") String userId);

    /** 按名称查(查重) */
    Disease findByUserIdAndName(@Param("userId") String userId, @Param("name") String name);

    /** 创建 */
    int insert(Disease disease);

    /** 更新(任选字段) */
    int update(Disease disease);

    /** 删除(单条,带 userId 防止越权) */
    int deleteById(@Param("id") String id, @Param("userId") String userId);

    /** 计数(用于判断是否还有同名) */
    int countByUserIdAndNameExcludeId(@Param("userId") String userId,
                                      @Param("name") String name,
                                      @Param("excludeId") String excludeId);
}
