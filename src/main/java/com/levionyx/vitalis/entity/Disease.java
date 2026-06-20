package com.levionyx.vitalis.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 病种实体,对应 diseases 表。
 */
@Data
public class Disease {

    private String id;
    private String userId;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
