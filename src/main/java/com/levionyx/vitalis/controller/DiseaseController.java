package com.levionyx.vitalis.controller;

import com.levionyx.vitalis.common.ApiResult;
import com.levionyx.vitalis.dto.DiseaseRequest;
import com.levionyx.vitalis.entity.Disease;
import com.levionyx.vitalis.security.CurrentUser;
import com.levionyx.vitalis.service.DiseaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 病种 CRUD(API.md 第 3 节)。
 *
 * <p>所有路径在 {@code /api/diseases} 下,被 AuthInterceptor 鉴权。
 */
@RestController
@RequestMapping("/api/diseases")
@RequiredArgsConstructor
public class DiseaseController {

    private final DiseaseService diseaseService;

    /** 3.1 列表 */
    @GetMapping
    public ApiResult<List<Disease>> list() {
        return ApiResult.ok(diseaseService.list(CurrentUser.id()));
    }

    /** 3.2 详情 */
    @GetMapping("/{id}")
    public ApiResult<Disease> get(@PathVariable String id) {
        return ApiResult.ok(diseaseService.get(CurrentUser.id(), id));
    }

    /** 3.3 创建 */
    @PostMapping
    public ApiResult<Disease> create(@Valid @RequestBody DiseaseRequest req) {
        return ApiResult.ok(diseaseService.create(CurrentUser.id(), req));
    }

    /** 3.4 更新 */
    @PutMapping("/{id}")
    public ApiResult<Disease> update(@PathVariable String id,
                                     @Valid @RequestBody DiseaseRequest req) {
        return ApiResult.ok(diseaseService.update(CurrentUser.id(), id, req));
    }

    /** 3.5 删除(级联) */
    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable String id) {
        diseaseService.delete(CurrentUser.id(), id);
        return ApiResult.ok();
    }
}
