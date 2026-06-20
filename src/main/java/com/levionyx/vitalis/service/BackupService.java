package com.levionyx.vitalis.service;

import com.levionyx.vitalis.dto.AppDataSnapshot;
import com.levionyx.vitalis.dto.UserResponse;
import com.levionyx.vitalis.entity.*;
import com.levionyx.vitalis.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 备份 / 导入 / 重置。
 *
 * <p>导入 / 重置 都在一个事务里跑,失败全回滚。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BackupService {

    private final UserMapper userMapper;
    private final DiseaseMapper diseaseMapper;
    private final MedicationMapper medicationMapper;
    private final MedicationLogMapper medicationLogMapper;
    private final HealthIndicatorMapper indicatorMapper;
    private final HealthRecordMapper recordMapper;
    private final AppointmentMapper appointmentMapper;

    /* ========== 9.1 导出 ========== */

    public AppDataSnapshot exportAll(String userId) {
        User u = userMapper.findById(userId);
        AppDataSnapshot snap = new AppDataSnapshot();
        snap.setUserProfile(u == null ? null : UserResponse.from(u));
        snap.setDiseases(diseaseMapper.findByUserId(userId));
        snap.setMedications(medicationMapper.findByUserId(userId, null));
        snap.setMedicationLogs(medicationLogMapper.findByUserId(userId, null, null, null));
        snap.setHealthIndicators(indicatorMapper.findByUserId(userId, null));
        snap.setHealthRecords(recordMapper.findByUserId(userId, null, null, null));
        snap.setAppointments(appointmentMapper.findByUserId(userId, null, null, null, null));
        snap.setInitialized(true);
        return snap;
    }

    /* ========== 9.2 导入(覆盖,事务) ========== */

    @Transactional(rollbackFor = Exception.class)
    public void importAll(String userId, AppDataSnapshot snap) {
        if (snap == null) {
            throw new IllegalArgumentException("快照为空");
        }
        log.info("[backup.import] userId={} 开始导入快照", userId);

        // 1) 清空(用 FK CASCADE 自动级联,但只清当前用户的)
        clearAll(userId);

        // 2) 重建顺序:diseases → medications / indicators / appointments → records / logs
        if (snap.getDiseases() != null) {
            for (Disease d : snap.getDiseases()) {
                d.setUserId(userId);
                diseaseMapper.insert(d);
            }
        }
        if (snap.getMedications() != null) {
            for (Medication m : snap.getMedications()) {
                m.setUserId(userId);
                medicationMapper.insert(m);
            }
        }
        if (snap.getHealthIndicators() != null) {
            for (HealthIndicator i : snap.getHealthIndicators()) {
                i.setUserId(userId);
                indicatorMapper.insert(i);
            }
        }
        if (snap.getAppointments() != null) {
            for (Appointment a : snap.getAppointments()) {
                a.setUserId(userId);
                appointmentMapper.insert(a);
            }
        }
        if (snap.getMedicationLogs() != null) {
            for (MedicationLog l : snap.getMedicationLogs()) {
                l.setUserId(userId);
                medicationLogMapper.insert(l);
            }
        }
        if (snap.getHealthRecords() != null) {
            for (HealthRecord r : snap.getHealthRecords()) {
                r.setUserId(userId);
                recordMapper.insert(r);
            }
        }

        log.info("[backup.import] userId={} 导入完成", userId);
    }

    /* ========== 9.3 重置(清业务数据,留账户) ========== */

    @Transactional(rollbackFor = Exception.class)
    public void reset(String userId) {
        log.info("[backup.reset] userId={} 重置业务数据", userId);
        clearAll(userId);
    }

    /**
     * 清空当前用户所有业务数据。
     * <p>需要 mapper 提供按 userId 删的 SQL。
     * <p>由于现有 mapper 没全 userId 删,临时用 findByUserId + deleteById 实现。
     */
    private void clearAll(String userId) {
        for (Medication m : medicationMapper.findByUserId(userId, null)) {
            medicationMapper.deleteById(m.getId(), userId);
        }
        for (HealthIndicator i : indicatorMapper.findByUserId(userId, null)) {
            indicatorMapper.deleteById(i.getId(), userId);
        }
        for (Appointment a : appointmentMapper.findByUserId(userId, null, null, null, null)) {
            appointmentMapper.deleteById(a.getId(), userId);
        }
        for (MedicationLog l : medicationLogMapper.findByUserId(userId, null, null, null)) {
            medicationLogMapper.deleteById(l.getId());
        }
        for (HealthRecord r : recordMapper.findByUserId(userId, null, null, null)) {
            recordMapper.deleteById(r.getId(), userId);
        }
        for (Disease d : diseaseMapper.findByUserId(userId)) {
            diseaseMapper.deleteById(d.getId(), userId);
        }
    }
}
