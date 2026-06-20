package com.levionyx.vitalis.mapper;

import com.levionyx.vitalis.entity.Appointment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface AppointmentMapper {

    /** 列表 + 多种过滤 */
    List<Appointment> findByUserId(@Param("userId") String userId,
                                   @Param("diseaseId") String diseaseId,
                                   @Param("from") LocalDate from,
                                   @Param("to") LocalDate to,
                                   @Param("completed") Boolean completed);

    Appointment findById(@Param("id") String id);

    Appointment findByIdAndUserId(@Param("id") String id, @Param("userId") String userId);

    int insert(Appointment appointment);

    int update(Appointment appointment);

    int deleteById(@Param("id") String id, @Param("userId") String userId);

    int countDiseaseOfUser(@Param("diseaseId") String diseaseId, @Param("userId") String userId);
}
