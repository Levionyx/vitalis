package com.levionyx.vitalis.service;

import com.levionyx.vitalis.common.BizException;
import com.levionyx.vitalis.common.ErrorCode;
import com.levionyx.vitalis.dto.IndicatorRequest;
import com.levionyx.vitalis.entity.HealthIndicator;
import com.levionyx.vitalis.mapper.HealthIndicatorMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class HealthIndicatorService {

    private final HealthIndicatorMapper mapper;

    public List<HealthIndicator> list(String userId, String diseaseId) {
        return mapper.findByUserId(userId, diseaseId);
    }

    public HealthIndicator get(String userId, String id) {
        HealthIndicator i = mapper.findByIdAndUserId(id, userId);
        if (i == null) throw new BizException(ErrorCode.NOT_FOUND, "指标不存在");
        return i;
    }

    public HealthIndicator create(String userId, IndicatorRequest req) {
        if (mapper.countDiseaseOfUser(req.getDiseaseId(), userId) == 0) {
            throw new BizException(ErrorCode.BAD_REQUEST, "病种不存在或无权访问");
        }

        HealthIndicator i = new HealthIndicator();
        i.setId(generateId("ind"));
        i.setUserId(userId);
        i.setDiseaseId(req.getDiseaseId());
        i.setName(req.getName().trim());
        i.setUnit(req.getUnit().trim());
        i.setNormalMin(req.getNormalMin());
        i.setNormalMax(req.getNormalMax());
        i.setDescription(req.getDescription());
        LocalDateTime now = LocalDateTime.now();
        i.setCreatedAt(now);
        i.setUpdatedAt(now);

        mapper.insert(i);
        return i;
    }

    public HealthIndicator update(String userId, String id, IndicatorRequest req) {
        HealthIndicator i = get(userId, id);

        if (req.getDiseaseId() != null && !req.getDiseaseId().equals(i.getDiseaseId())) {
            if (mapper.countDiseaseOfUser(req.getDiseaseId(), userId) == 0) {
                throw new BizException(ErrorCode.BAD_REQUEST, "新病种不存在或无权访问");
            }
            i.setDiseaseId(req.getDiseaseId());
        }

        if (req.getName() != null && !req.getName().isBlank()) i.setName(req.getName().trim());
        if (req.getUnit() != null) i.setUnit(req.getUnit().trim());
        if (req.getNormalMin() != null) i.setNormalMin(req.getNormalMin());
        if (req.getNormalMax() != null) i.setNormalMax(req.getNormalMax());
        if (req.getDescription() != null) i.setDescription(req.getDescription());
        i.setUpdatedAt(LocalDateTime.now());

        mapper.update(i);
        return i;
    }

    public void delete(String userId, String id) {
        if (mapper.findByIdAndUserId(id, userId) == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "指标不存在");
        }
        mapper.deleteById(id, userId);
        // health_records 由 FK ON DELETE CASCADE 自动清理
    }

    private String generateId(String prefix) {
        long ts = System.currentTimeMillis();
        int rand = ThreadLocalRandom.current().nextInt(100_000, 1_000_000);
        return prefix + "-" + ts + "-" + rand;
    }
}
