package com.levionyx.vitalis.service;

import com.levionyx.vitalis.common.BizException;
import com.levionyx.vitalis.common.ErrorCode;
import com.levionyx.vitalis.dto.DiseaseRequest;
import com.levionyx.vitalis.entity.Disease;
import com.levionyx.vitalis.mapper.DiseaseMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 病种业务逻辑。
 *
 * <p>所有读写都限定到当前 userId,防止越权。
 * 名称在同一用户下唯一,改重名要查重。
 * 删除走级联(SQL FK ON DELETE CASCADE),业务层不需手写事务。
 */
@Service
@RequiredArgsConstructor
public class DiseaseService {

    private final DiseaseMapper diseaseMapper;

    public List<Disease> list(String userId) {
        return diseaseMapper.findByUserId(userId);
    }

    public Disease get(String userId, String id) {
        Disease d = diseaseMapper.findByIdAndUserId(id, userId);
        if (d == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "病种不存在");
        }
        return d;
    }

    public Disease create(String userId, DiseaseRequest req) {
        // 同名查重
        Disease exist = diseaseMapper.findByUserIdAndName(userId, req.getName());
        if (exist != null) {
            throw new BizException(ErrorCode.CONFLICT, "已存在同名病种");
        }

        Disease d = new Disease();
        d.setId(generateId("disease"));
        d.setUserId(userId);
        d.setName(req.getName().trim());
        d.setDescription(req.getDescription());
        LocalDateTime now = LocalDateTime.now();
        d.setCreatedAt(now);
        d.setUpdatedAt(now);

        diseaseMapper.insert(d);
        return d;
    }

    public Disease update(String userId, String id, DiseaseRequest req) {
        Disease d = get(userId, id);   // 校验存在 + 归属

        // 改名时查重
        if (req.getName() != null && !req.getName().isBlank()
                && !req.getName().equals(d.getName())) {
            int dup = diseaseMapper.countByUserIdAndNameExcludeId(userId, req.getName(), id);
            if (dup > 0) {
                throw new BizException(ErrorCode.CONFLICT, "已存在同名病种");
            }
        }

        d.setName(req.getName() != null ? req.getName().trim() : d.getName());
        d.setDescription(req.getDescription() != null ? req.getDescription() : d.getDescription());
        d.setUpdatedAt(LocalDateTime.now());

        diseaseMapper.update(d);
        return d;
    }

    public void delete(String userId, String id) {
        // 先校验归属,避免错删
        Disease d = diseaseMapper.findByIdAndUserId(id, userId);
        if (d == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "病种不存在");
        }
        diseaseMapper.deleteById(id, userId);
        // 关联的 medications / healthIndicators / appointments
        // 会被 FK ON DELETE CASCADE 自动清理
    }

    /* ========== helpers ========== */

    private String generateId(String prefix) {
        long ts = System.currentTimeMillis();
        int rand = ThreadLocalRandom.current().nextInt(100_000, 1_000_000);
        return prefix + "-" + ts + "-" + rand;
    }
}
