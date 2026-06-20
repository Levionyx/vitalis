package com.levionyx.vitalis.controller;

import com.levionyx.vitalis.common.ApiResult;
import com.levionyx.vitalis.dto.MedicationRequest;
import com.levionyx.vitalis.dto.ToggleLogRequest;
import com.levionyx.vitalis.entity.Medication;
import com.levionyx.vitalis.entity.MedicationLog;
import com.levionyx.vitalis.security.CurrentUser;
import com.levionyx.vitalis.service.MedicationLogService;
import com.levionyx.vitalis.service.MedicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 药物 CRUD(API.md 第 4 节)
 *  + 用药打卡 toggle(API.md 5.2 节,挂在 medications/:id 下)
 */
@RestController
@RequestMapping("/api/medications")
@RequiredArgsConstructor
public class MedicationController {

    private final MedicationService medicationService;
    private final MedicationLogService medicationLogService;

    /** 4.1 列表(支持 ?diseaseId= 过滤) */
    @GetMapping
    public ApiResult<List<Medication>> list(@RequestParam(required = false) String diseaseId) {
        return ApiResult.ok(medicationService.list(CurrentUser.id(), diseaseId));
    }

    /** 4.2 详情 */
    @GetMapping("/{id}")
    public ApiResult<Medication> get(@PathVariable String id) {
        return ApiResult.ok(medicationService.get(CurrentUser.id(), id));
    }

    /** 4.3 创建 */
    @PostMapping
    public ApiResult<Medication> create(@Valid @RequestBody MedicationRequest req) {
        return ApiResult.ok(medicationService.create(CurrentUser.id(), req));
    }

    /** 4.4 更新 */
    @PutMapping("/{id}")
    public ApiResult<Medication> update(@PathVariable String id,
                                        @Valid @RequestBody MedicationRequest req) {
        return ApiResult.ok(medicationService.update(CurrentUser.id(), id, req));
    }

    /** 4.5 删除(级联 medication_logs) */
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable String id) {
        medicationService.delete(CurrentUser.id(), id);
        return ApiResult.ok();
    }

    /**
     * 5.2 toggle 用药打卡。
     *
     * <p>URL: {@code POST /api/medications/:id/logs/toggle}
     * 请求体: {@code { "date": "YYYY-MM-DD" }}
     *
     * <p>返回 {log, medication}:一次请求同时返回日志和更新后的药物,
     * 避免前端发起第二次 medicationList 请求造成竞态。
     */
    @PostMapping("/{id}/logs/toggle")
    public ApiResult<Map<String, Object>> toggleLog(
            @PathVariable String id,
            @Valid @RequestBody ToggleLogRequest req) {
        Map<String, Object> result = medicationLogService.toggleWithMedication(
                CurrentUser.id(), id, req.getDate());
        return ApiResult.ok(result);
    }
}
