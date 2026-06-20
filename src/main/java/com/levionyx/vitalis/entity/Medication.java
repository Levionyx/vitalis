package com.levionyx.vitalis.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 药物实体,对应 medications 表。
 */
@Data
public class Medication {

    private String id;
    private String userId;
    private String diseaseId;
    private String name;
    private String dosage;            // 剂量描述,如 "0.5mg"
    private String frequency;         // 频次描述,如 "每日一次"
    private String reminderTime;      // HH:mm
    private Integer stock;            // 当前库存
    private Integer stockWarningLevel; // 低库存阈值
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
