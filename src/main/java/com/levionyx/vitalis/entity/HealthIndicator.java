package com.levionyx.vitalis.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 检测指标定义(对应 health_indicators 表)。
 *
 * <p>normalMin / normalMax 为 null 表示不设限。
 */
@Data
public class HealthIndicator {

    private String id;
    private String userId;
    private String diseaseId;
    private String name;
    private String unit;
    private BigDecimal normalMin;
    private BigDecimal normalMax;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
