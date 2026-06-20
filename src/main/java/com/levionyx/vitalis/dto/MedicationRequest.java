package com.levionyx.vitalis.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 药物创建 / 更新请求体。
 *
 * <p>create 时 diseaseId + name 必填;update 时全可选。
 */
@Data
public class MedicationRequest {

    @NotBlank(message = "病种 ID 不能为空")
    private String diseaseId;

    @NotBlank(message = "药物名称不能为空")
    @Size(max = 64, message = "名称不能超过 64 字符")
    private String name;

    @Size(max = 32, message = "剂量描述不超过 32 字符")
    private String dosage;

    @Size(max = 32, message = "频次描述不超过 32 字符")
    private String frequency;

    /** HH:mm 格式 */
    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "提醒时间格式应为 HH:mm")
    private String reminderTime;

    @Min(value = 0, message = "库存不能为负数")
    private Integer stock;

    @Min(value = 0, message = "低库存阈值不能为负数")
    private Integer stockWarningLevel;

    private Boolean isActive;
}
