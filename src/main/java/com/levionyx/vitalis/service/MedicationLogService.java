package com.levionyx.vitalis.service;

import com.levionyx.vitalis.common.BizException;
import com.levionyx.vitalis.common.ErrorCode;
import com.levionyx.vitalis.entity.Medication;
import com.levionyx.vitalis.entity.MedicationLog;
import com.levionyx.vitalis.mapper.MedicationLogMapper;
import com.levionyx.vitalis.mapper.MedicationMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 用药打卡业务 —— 最复杂的一章。
 *
 * <p>关键难点(toggle):
 * <ul>
 *   <li>无记录 → 新建 taken=true,stock-1</li>
 *   <li>已有 taken=true → 删除记录,stock+1(取消)</li>
 *   <li>已有 taken=false(占位) → 改为 taken=true,stock-1</li>
 *   <li><strong>库存调整和日志生成必须在同一事务里</strong></li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MedicationLogService {

    private final MedicationLogMapper logMapper;
    private final MedicationMapper medMapper;
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final DateTimeFormatter HHMMSS = DateTimeFormatter.ofPattern("HH:mm:ss");

    public List<MedicationLog> list(String userId, String medicationId,
                                    LocalDate from, LocalDate to) {
        return logMapper.findByUserId(userId, medicationId, from, to);
    }

    /**
     * 5.2 toggle 用药打卡(事务核心)。
     *
     * @return 新状态:有记录(taken=true)或 null(取消)
     */
    @Transactional(rollbackFor = Exception.class)
    public MedicationLog toggle(String userId, String medicationId, LocalDate date) {
        // 1) 校验药物归属
        Medication med = medMapper.findByIdAndUserId(medicationId, userId);
        if (med == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "药物不存在");
        }

        // 2) 查当日日志
        MedicationLog existing = logMapper.findByMedicationAndDate(medicationId, date);

        if (existing == null) {
            // 情况 A:无记录 → 新建 taken=true,stock-1
            if (med.getStock() <= 0) {
                throw new BizException(ErrorCode.BAD_REQUEST, "库存不足,无法打卡");
            }
            MedicationLog log = new MedicationLog();
            log.setId(generateId("log"));
            log.setUserId(userId);
            log.setMedicationId(medicationId);
            log.setLogDate(date);
            log.setTaken(true);
            log.setTakenAt(LocalTime.now());
            log.setCreatedAt(LocalDateTime.now());
            logMapper.insert(log);

            // 库存 -1
            med.setStock(med.getStock() - 1);
            med.setUpdatedAt(LocalDateTime.now());
            medMapper.update(med);

            return log;
        }

        if (Boolean.TRUE.equals(existing.getTaken())) {
            // 情况 B:已 taken=true → 删除(取消),stock+1
            logMapper.deleteById(existing.getId());
            med.setStock(med.getStock() + 1);
            med.setUpdatedAt(LocalDateTime.now());
            medMapper.update(med);
            return null;
        }

        // 情况 C:taken=false(占位) → 改为 taken=true,stock-1
        if (med.getStock() <= 0) {
            throw new BizException(ErrorCode.BAD_REQUEST, "库存不足,无法打卡");
        }
        existing.setTaken(true);
        existing.setTakenAt(LocalTime.now());
        logMapper.update(existing);

        med.setStock(med.getStock() - 1);
        med.setUpdatedAt(LocalDateTime.now());
        medMapper.update(med);
        return existing;
    }

    public void delete(String userId, String id) {
        MedicationLog log = logMapper.findById(id);
        if (log == null || !log.getUserId().equals(userId)) {
            throw new BizException(ErrorCode.NOT_FOUND, "打卡记录不存在");
        }
        logMapper.deleteById(id);
        // 注意:删除打卡**不退回库存**(API.md 未规定)
    }

    /** DTO 转换:logDate → date, takenAt HH:mm:ss → HH:mm(可选截断) */
    public java.util.Map<String, Object> toView(MedicationLog log) {
        if (log == null) return null;
        java.util.Map<String, Object> m = new java.util.LinkedHashMap<>();
        m.put("id", log.getId());
        m.put("medicationId", log.getMedicationId());
        m.put("date", log.getLogDate() != null ? log.getLogDate().toString() : null);
        m.put("taken", log.getTaken());
        m.put("takenAt", log.getTakenAt() != null ? log.getTakenAt().toString().substring(0, 5) : null);
        m.put("note", log.getNote());
        m.put("createdAt", log.getCreatedAt() != null ? log.getCreatedAt().format(ISO) : null);
        return m;
    }

    /** 药物转简化的 view(只取 UI 需要的字段) */
    public java.util.Map<String, Object> medToView(Medication m) {
        if (m == null) return null;
        java.util.Map<String, Object> r = new java.util.LinkedHashMap<>();
        r.put("id", m.getId());
        r.put("userId", m.getUserId());
        r.put("diseaseId", m.getDiseaseId());
        r.put("name", m.getName());
        r.put("dosage", m.getDosage());
        r.put("frequency", m.getFrequency());
        r.put("reminderTime", m.getReminderTime());
        r.put("stock", m.getStock());
        r.put("stockWarningLevel", m.getStockWarningLevel());
        r.put("isActive", m.getIsActive());
        r.put("createdAt", m.getCreatedAt() != null ? m.getCreatedAt().format(ISO) : null);
        r.put("updatedAt", m.getUpdatedAt() != null ? m.getUpdatedAt().format(ISO) : null);
        return r;
    }

    /**
     * toggle 并把更新后的 medication 一起返回(原子操作,避免前端二次请求)。
     *
     * <p>返回 {log, medication}:log 为 null 表示取消;medication 始终是最新的。
     */
    @Transactional(rollbackFor = Exception.class)
    public java.util.Map<String, Object> toggleWithMedication(String userId, String medicationId, LocalDate date) {
        MedicationLog log = toggle(userId, medicationId, date);
        Medication med = medMapper.findByIdAndUserId(medicationId, userId);
        java.util.Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("log", toView(log));
        result.put("medication", medToView(med));
        return result;
    }

    private String generateId(String prefix) {
        long ts = System.currentTimeMillis();
        int rand = ThreadLocalRandom.current().nextInt(100_000, 1_000_000);
        return prefix + "-" + ts + "-" + rand;
    }
}
