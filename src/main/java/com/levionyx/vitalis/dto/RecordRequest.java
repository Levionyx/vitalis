package com.levionyx.vitalis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class RecordRequest {

    @NotBlank(message = "指标 ID 不能为空")
    private String indicatorId;

    @NotNull(message = "记录日期不能为空")
    private LocalDate date;

    @NotNull(message = "数值不能为空")
    private BigDecimal value;

    @Size(max = 500, message = "备注不超过 500 字符")
    private String note;
}
