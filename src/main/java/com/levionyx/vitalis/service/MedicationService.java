package com.levionyx.vitalis.service;

import com.levionyx.vitalis.common.BizException;
import com.levionyx.vitalis.common.ErrorCode;
import com.levionyx.vitalis.dto.MedicationRequest;
import com.levionyx.vitalis.entity.Medication;
import com.levionyx.vitalis.mapper.MedicationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class MedicationService {

    private final MedicationMapper medicationMapper;

    public List<Medication> list(String userId, String diseaseId) {
        return medicationMapper.findByUserId(userId, diseaseId);
    }

    public Medication get(String userId, String id) {
        Medication m = medicationMapper.findByIdAndUserId(id, userId);
        if (m == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "药物不存在");
        }
        return m;
    }

    public Medication create(String userId, MedicationRequest req) {
        // 校验 diseaseId 属于该 user
        if (medicationMapper.countDiseaseOfUser(req.getDiseaseId(), userId) == 0) {
            throw new BizException(ErrorCode.BAD_REQUEST, "病种不存在或无权访问");
        }

        Medication m = new Medication();
        m.setId(generateId("med"));
        m.setUserId(userId);
        m.setDiseaseId(req.getDiseaseId());
        m.setName(req.getName().trim());
        m.setDosage(req.getDosage());
        m.setFrequency(req.getFrequency());
        m.setReminderTime(req.getReminderTime());
        m.setStock(req.getStock() != null ? req.getStock() : 0);
        m.setStockWarningLevel(req.getStockWarningLevel() != null ? req.getStockWarningLevel() : 0);
        m.setIsActive(req.getIsActive() != null ? req.getIsActive() : Boolean.TRUE);
        LocalDateTime now = LocalDateTime.now();
        m.setCreatedAt(now);
        m.setUpdatedAt(now);

        medicationMapper.insert(m);
        return m;
    }

    public Medication update(String userId, String id, MedicationRequest req) {
        Medication m = get(userId, id);

        // 如果改 diseaseId,要校验新病种也属于自己
        if (req.getDiseaseId() != null && !req.getDiseaseId().equals(m.getDiseaseId())) {
            if (medicationMapper.countDiseaseOfUser(req.getDiseaseId(), userId) == 0) {
                throw new BizException(ErrorCode.BAD_REQUEST, "新病种不存在或无权访问");
            }
            m.setDiseaseId(req.getDiseaseId());
        }

        if (req.getName() != null && !req.getName().isBlank()) m.setName(req.getName().trim());
        if (req.getDosage() != null) m.setDosage(req.getDosage());
        if (req.getFrequency() != null) m.setFrequency(req.getFrequency());
        if (req.getReminderTime() != null) m.setReminderTime(req.getReminderTime());
        if (req.getStock() != null) m.setStock(req.getStock());
        if (req.getStockWarningLevel() != null) m.setStockWarningLevel(req.getStockWarningLevel());
        if (req.getIsActive() != null) m.setIsActive(req.getIsActive());
        m.setUpdatedAt(LocalDateTime.now());

        medicationMapper.update(m);
        return m;
    }

    public void delete(String userId, String id) {
        // 校验存在 + 归属
        if (medicationMapper.findByIdAndUserId(id, userId) == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "药物不存在");
        }
        medicationMapper.deleteById(id, userId);
        // 关联的 medication_logs 会被 FK ON DELETE CASCADE 自动清理
    }

    /* ========== helpers ========== */

    private String generateId(String prefix) {
        long ts = System.currentTimeMillis();
        int rand = ThreadLocalRandom.current().nextInt(100_000, 1_000_000);
        return prefix + "-" + ts + "-" + rand;
    }
}
