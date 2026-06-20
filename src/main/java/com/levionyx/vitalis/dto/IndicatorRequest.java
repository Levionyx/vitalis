package com.levionyx.vitalis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class IndicatorRequest {

    @NotBlank(message = "病种 ID 不能为空")
    private String diseaseId;

    @NotBlank(message = "指标名称不能为空")
    @Size(max = 64, message = "名称不超过 64 字符")
    private String name;

    @NotBlank(message = "单位不能为空")
    @Size(max = 16, message = "单位不超过 16 字符")
    private String unit;

    private BigDecimal normalMin;
    private BigDecimal normalMax;

    @Size(max = 500, message = "说明不超过 500 字符")
    private String description;
}
