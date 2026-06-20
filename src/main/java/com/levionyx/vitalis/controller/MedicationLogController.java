package com.levionyx.vitalis.controller;

import com.levionyx.vitalis.common.ApiResult;
import com.levionyx.vitalis.entity.MedicationLog;
import com.levionyx.vitalis.security.CurrentUser;
import com.levionyx.vitalis.service.MedicationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 用药打卡(API.md 第 5 节)。
 *
 * <p>5.1 列表 / 5.3 删除 都在这里。
 * 5.2 toggle 端点 URL 是 {@code /medications/:id/logs/toggle},挂在 MedicationController。
 */
@RestController
@RequestMapping("/api/medication-logs")
@RequiredArgsConstructor
public class MedicationLogController {

    private final MedicationLogService service;

    /** 5.1 列表 */
    @GetMapping
    public ApiResult<List<Map<String, Object>>> list(
            @RequestParam(required = false) String medicationId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        List<MedicationLog> logs = service.list(CurrentUser.id(), medicationId, from, to);
        return ApiResult.ok(logs.stream().map(service::toView).toList());
    }

    /** 5.3 删除 */
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable String id) {
        service.delete(CurrentUser.id(), id);
        return ApiResult.ok();
    }
}
