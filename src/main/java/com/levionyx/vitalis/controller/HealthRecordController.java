package com.levionyx.vitalis.controller;

import com.levionyx.vitalis.common.ApiResult;
import com.levionyx.vitalis.dto.RecordRequest;
import com.levionyx.vitalis.entity.HealthRecord;
import com.levionyx.vitalis.security.CurrentUser;
import com.levionyx.vitalis.service.HealthRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 检测数值记录(API.md 第 7 节)。
 */
@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
public class HealthRecordController {

    private final HealthRecordService service;

    @GetMapping
    public ApiResult<List<Map<String, Object>>> list(
            @RequestParam(required = false) String indicatorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        List<HealthRecord> list = service.list(CurrentUser.id(), indicatorId, from, to);
        return ApiResult.ok(list.stream().map(service::toView).toList());
    }

    @PostMapping
    public ApiResult<Map<String, Object>> create(@Valid @RequestBody RecordRequest req) {
        return ApiResult.ok(service.toView(service.create(CurrentUser.id(), req)));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable String id) {
        service.delete(CurrentUser.id(), id);
        return ApiResult.ok();
    }
}
