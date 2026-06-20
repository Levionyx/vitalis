package com.levionyx.vitalis.mapper;

import com.levionyx.vitalis.entity.HealthIndicator;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface HealthIndicatorMapper {

    List<HealthIndicator> findByUserId(@Param("userId") String userId,
                                       @Param("diseaseId") String diseaseId);

    HealthIndicator findById(@Param("id") String id);

    HealthIndicator findByIdAndUserId(@Param("id") String id, @Param("userId") String userId);

    int insert(HealthIndicator indicator);

    int update(HealthIndicator indicator);

    int deleteById(@Param("id") String id, @Param("userId") String userId);

    int countDiseaseOfUser(@Param("diseaseId") String diseaseId, @Param("userId") String userId);
}
