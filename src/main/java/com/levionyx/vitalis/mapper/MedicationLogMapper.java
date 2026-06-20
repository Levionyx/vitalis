package com.levionyx.vitalis.mapper;

import com.levionyx.vitalis.entity.MedicationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface MedicationLogMapper {

    /** 列表 + 多种过滤 */
    List<MedicationLog> findByUserId(@Param("userId") String userId,
                                    @Param("medicationId") String medicationId,
                                    @Param("from") LocalDate from,
                                    @Param("to") LocalDate to);

    /** 当天的打卡(用唯一索引 (medication_id, log_date) 查) */
    MedicationLog findByMedicationAndDate(@Param("medicationId") String medicationId,
                                          @Param("date") LocalDate date);

    /** 按 ID 查 */
    MedicationLog findById(@Param("id") String id);

    int insert(MedicationLog log);

    int update(MedicationLog log);

    int deleteById(@Param("id") String id);
}
