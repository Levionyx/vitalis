package com.levionyx.vitalis.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * POST /api/medications/:id/logs/toggle 请求体。
 *
 * <p>API.md 5.2 节约定:请求体 { "date": "YYYY-MM-DD" }
 */
@Data
public class ToggleLogRequest {

    @NotNull(message = "date 不能为空")
    private LocalDate date;
}