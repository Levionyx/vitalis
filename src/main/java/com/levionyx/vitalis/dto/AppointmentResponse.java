package com.levionyx.vitalis.dto;

import com.levionyx.vitalis.entity.Appointment;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 复诊响应(把实体转为前端约定的字段名)。
 *
 * <p>前端期望 {@code date} / {@code time} 字段(API.md 1.1 节约定),
 * 后端实体用 {@code apptDate} / {@code apptTime} 区分 time 字段(因为 Appointment 没有 createdAt 字段命名冲突)。
 */
@Data
public class AppointmentResponse {

    private String id;
    private String diseaseId;
    private String date;             // YYYY-MM-DD
    private String time;             // HH:mm 或 null
    private String hospital;
    private String doctor;
    private String purpose;
    private Boolean completed;
    private String note;
    private String createdAt;
    private String updatedAt;

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HH:mm");

    public static AppointmentResponse from(Appointment a) {
        AppointmentResponse r = new AppointmentResponse();
        r.id = a.getId();
        r.diseaseId = a.getDiseaseId();
        r.date = a.getApptDate() != null ? a.getApptDate().toString() : null;
        r.time = a.getApptTime() != null ? a.getApptTime().format(HHMM) : null;
        r.hospital = a.getHospital();
        r.doctor = a.getDoctor();
        r.purpose = a.getPurpose();
        r.completed = a.getCompleted();
        r.note = a.getNote();
        r.createdAt = a.getCreatedAt() != null ? a.getCreatedAt().format(ISO) : null;
        r.updatedAt = a.getUpdatedAt() != null ? a.getUpdatedAt().format(ISO) : null;
        return r;
    }
}
