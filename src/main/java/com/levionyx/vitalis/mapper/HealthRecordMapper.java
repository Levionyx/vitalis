package com.levionyx.vitalis.mapper;

import com.levionyx.vitalis.entity.HealthRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface HealthRecordMapper {

    /** 列表 + 多种过滤 */
    List<HealthRecord> findByUserId(@Param("userId") String userId,
                                    @Param("indicatorId") String indicatorId,
                                    @Param("from") LocalDate from,
                                    @Param("to") LocalDate to);

    HealthRecord findByIdAndUserId(@Param("id") String id, @Param("userId") String userId);

    int insert(HealthRecord record);

    int deleteById(@Param("id") String id, @Param("userId") String userId);

    int countIndicatorOfUser(@Param("indicatorId") String indicatorId, @Param("userId") String userId);
}
