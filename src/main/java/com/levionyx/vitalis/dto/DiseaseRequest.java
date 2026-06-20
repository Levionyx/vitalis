package com.levionyx.vitalis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 病种创建 / 更新请求体。
 */
@Data
public class DiseaseRequest {

    @NotBlank(message = "病种名称不能为空")
    @Size(max = 64, message = "名称不能超过 64 字符")
    private String name;

    @Size(max = 500, message = "描述不能超过 500 字符")
    private String description;
}
