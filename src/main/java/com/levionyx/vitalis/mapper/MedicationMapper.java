package com.levionyx.vitalis.mapper;

import com.levionyx.vitalis.entity.Medication;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MedicationMapper {

    /** 列出当前用户全部药物(可选按 diseaseId 过滤) */
    List<Medication> findByUserId(@Param("userId") String userId,
                                  @Param("diseaseId") String diseaseId);

    /** 按 ID 查 */
    Medication findById(@Param("id") String id);

    /** 按 ID 查 + 限定归属用户 */
    Medication findByIdAndUserId(@Param("id") String id, @Param("userId") String userId);

    /** 创建 */
    int insert(Medication medication);

    /** 更新(任选字段) */
    int update(Medication medication);

    /** 删除(带 userId 防越权) */
    int deleteById(@Param("id") String id, @Param("userId") String userId);

    /** 校验 diseaseId 是否属于该 user(创建/改时用) */
    int countDiseaseOfUser(@Param("diseaseId") String diseaseId, @Param("userId") String userId);
}
