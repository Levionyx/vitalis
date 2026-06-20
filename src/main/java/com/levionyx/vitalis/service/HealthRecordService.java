package com.levionyx.vitalis.service;

import com.levionyx.vitalis.common.BizException;
import com.levionyx.vitalis.common.ErrorCode;
import com.levionyx.vitalis.dto.RecordRequest;
import com.levionyx.vitalis.entity.HealthRecord;
import com.levionyx.vitalis.mapper.HealthRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class HealthRecordService {

    private final HealthRecordMapper mapper;
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public List<HealthRecord> list(String userId, String indicatorId,
                                   LocalDate from, LocalDate to) {
        return mapper.findByUserId(userId, indicatorId, from, to);
    }

    public HealthRecord create(String userId, RecordRequest req) {
        if (mapper.countIndicatorOfUser(req.getIndicatorId(), userId) == 0) {
            throw new BizException(ErrorCode.BAD_REQUEST, "指标不存在或无权访问");
        }
        HealthRecord r = new HealthRecord();
        r.setId(generateId("rec"));
        r.setUserId(userId);
        r.setIndicatorId(req.getIndicatorId());
        r.setRecordDate(req.getDate());
        r.setValue(req.getValue());
        r.setNote(req.getNote());
        r.setCreatedAt(LocalDateTime.now());
        mapper.insert(r);
        return r;
    }

    public void delete(String userId, String id) {
        if (mapper.findByIdAndUserId(id, userId) == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "记录不存在");
        }
        mapper.deleteById(id, userId);
    }

    /** 实体 → DTO 字段转换:recordDate → date, createdAt ISO 字符串 */
    public java.util.Map<String, Object> toView(HealthRecord r) {
        java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
        m.put("id", r.getId());
        m.put("indicatorId", r.getIndicatorId());
        m.put("date", r.getRecordDate() != null ? r.getRecordDate().toString() : null);
        m.put("value", r.getValue());
        m.put("note", r.getNote());
        m.put("createdAt", r.getCreatedAt() != null ? r.getCreatedAt().format(ISO) : null);
        return m;
    }

    private String generateId(String prefix) {
        long ts = System.currentTimeMillis();
        int rand = ThreadLocalRandom.current().nextInt(100_000, 1_000_000);
        return prefix + "-" + ts + "-" + rand;
    }
}
