package com.levionyx.vitalis.dto;

import com.levionyx.vitalis.entity.*;
import lombok.Data;

import java.util.List;

/**
 * 备份快照 —— 整库数据的打包,与前端 AppData 一致。
 *
 * <p>导入时按依赖顺序:先清,再插 diseases / meds / indicators / records / logs / appointments。
 */
@Data
public class AppDataSnapshot {

    private UserResponse userProfile;       // 不含 passwordHash
    private List<Disease> diseases;
    private List<Medication> medications;
    private List<MedicationLog> medicationLogs;
    private List<HealthIndicator> healthIndicators;
    private List<HealthRecord> healthRecords;
    private List<Appointment> appointments;
    private Boolean initialized;
}
