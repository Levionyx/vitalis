package com.levionyx.vitalis.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class MedicationLog {

    private String id;
    private String userId;
    private String medicationId;
    private LocalDate logDate;
    private Boolean taken;
    private LocalTime takenAt;
    private String note;
    private LocalDateTime createdAt;
}
