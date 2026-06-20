package com.levionyx.vitalis.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class HealthRecord {

    private String id;
    private String userId;
    private String indicatorId;
    private LocalDate recordDate;
    private BigDecimal value;
    private String note;
    private LocalDateTime createdAt;
}
