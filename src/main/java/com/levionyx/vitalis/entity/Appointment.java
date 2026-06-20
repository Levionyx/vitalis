package com.levionyx.vitalis.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class Appointment {

    private String id;
    private String userId;
    private String diseaseId;
    private LocalDate apptDate;
    private LocalTime apptTime;
    private String hospital;
    private String doctor;
    private String purpose;
    private Boolean completed;
    private String note;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
