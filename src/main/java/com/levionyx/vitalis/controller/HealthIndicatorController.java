package com.levionyx.vitalis.controller;

import com.levionyx.vitalis.common.ApiResult;
import com.levionyx.vitalis.dto.IndicatorRequest;
import com.levionyx.vitalis.entity.HealthIndicator;
import com.levionyx.vitalis.security.CurrentUser;
import com.levionyx.vitalis.service.HealthIndicatorService;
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

/**
 * 检测指标 CRUD(API.md 第 6 节)。
 */
@RestController
@RequestMapping("/api/indicators")
@RequiredArgsConstructor
public class HealthIndicatorController {

    private final HealthIndicatorService service;

    @GetMapping
    public ApiResult<List<HealthIndicator>> list(@RequestParam(required = false) String diseaseId) {
        return ApiResult.ok(service.list(CurrentUser.id(), diseaseId));
    }

    @GetMapping("/{id}")
    public ApiResult<HealthIndicator> get(@PathVariable String id) {
        return ApiResult.ok(service.get(CurrentUser.id(), id));
    }

    @PostMapping
    public ApiResult<HealthIndicator> create(@Valid @RequestBody IndicatorRequest req) {
        return ApiResult.ok(service.create(CurrentUser.id(), req));
    }

    @PutMapping("/{id}")
    public ApiResult<HealthIndicator> update(@PathVariable String id,
                                             @Valid @RequestBody IndicatorRequest req) {
        return ApiResult.ok(service.update(CurrentUser.id(), id, req));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable String id) {
        service.delete(CurrentUser.id(), id);
        return ApiResult.ok();
    }
}
