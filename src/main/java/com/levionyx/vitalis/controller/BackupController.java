package com.levionyx.vitalis.controller;

import com.levionyx.vitalis.common.ApiResult;
import com.levionyx.vitalis.dto.AppDataSnapshot;
import com.levionyx.vitalis.security.CurrentUser;
import com.levionyx.vitalis.service.BackupService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 备份 / 恢复 / 重置(API.md 第 9 节)。
 */
@RestController
@RequestMapping("/api/backup")
@RequiredArgsConstructor
public class BackupController {

    private final BackupService service;

    /** 9.1 导出 */
    @GetMapping
    public ApiResult<AppDataSnapshot> exportAll() {
        return ApiResult.ok(service.exportAll(CurrentUser.id()));
    }

    /** 9.2 导入(覆盖) */
    @PostMapping("/import")
    public ApiResult<Void> importAll(@RequestBody AppDataSnapshot snap) {
        service.importAll(CurrentUser.id(), snap);
        return ApiResult.ok();
    }

    /** 9.3 重置 */
    @PostMapping("/reset")
    public ApiResult<Void> reset() {
        service.reset(CurrentUser.id());
        return ApiResult.ok();
    }
}
