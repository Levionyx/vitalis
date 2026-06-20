package com.levionyx.vitalis.service;

import com.levionyx.vitalis.common.BizException;
import com.levionyx.vitalis.common.ErrorCode;
import com.levionyx.vitalis.dto.AppointmentRequest;
import com.levionyx.vitalis.entity.Appointment;
import com.levionyx.vitalis.mapper.AppointmentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentMapper mapper;
    private static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HH:mm");

    public List<Appointment> list(String userId, String diseaseId,
                                   LocalDate from, LocalDate to, Boolean completed) {
        return mapper.findByUserId(userId, diseaseId, from, to, completed);
    }

    public Appointment get(String userId, String id) {
        Appointment a = mapper.findByIdAndUserId(id, userId);
        if (a == null) throw new BizException(ErrorCode.NOT_FOUND, "复诊不存在");
        return a;
    }

    public Appointment create(String userId, AppointmentRequest req) {
        if (mapper.countDiseaseOfUser(req.getDiseaseId(), userId) == 0) {
            throw new BizException(ErrorCode.BAD_REQUEST, "病种不存在或无权访问");
        }

        Appointment a = new Appointment();
        a.setId(generateId("appt"));
        a.setUserId(userId);
        a.setDiseaseId(req.getDiseaseId());
        a.setApptDate(req.getDate());
        a.setApptTime(parseTime(req.getTime()));
        a.setHospital(req.getHospital());
        a.setDoctor(req.getDoctor());
        a.setPurpose(req.getPurpose());
        a.setCompleted(req.getCompleted() != null ? req.getCompleted() : false);
        a.setNote(req.getNote());
        LocalDateTime now = LocalDateTime.now();
        a.setCreatedAt(now);
        a.setUpdatedAt(now);

        mapper.insert(a);
        return a;
    }

    public Appointment update(String userId, String id, AppointmentRequest req) {
        Appointment a = get(userId, id);

        if (req.getDiseaseId() != null && !req.getDiseaseId().equals(a.getDiseaseId())) {
            if (mapper.countDiseaseOfUser(req.getDiseaseId(), userId) == 0) {
                throw new BizException(ErrorCode.BAD_REQUEST, "新病种不存在或无权访问");
            }
            a.setDiseaseId(req.getDiseaseId());
        }
        if (req.getDate() != null) a.setApptDate(req.getDate());
        if (req.getTime() != null) a.setApptTime(parseTime(req.getTime()));
        if (req.getHospital() != null) a.setHospital(req.getHospital());
        if (req.getDoctor() != null) a.setDoctor(req.getDoctor());
        if (req.getPurpose() != null) a.setPurpose(req.getPurpose());
        if (req.getCompleted() != null) a.setCompleted(req.getCompleted());
        if (req.getNote() != null) a.setNote(req.getNote());
        a.setUpdatedAt(LocalDateTime.now());

        mapper.update(a);
        return a;
    }

    public void delete(String userId, String id) {
        if (mapper.findByIdAndUserId(id, userId) == null) {
            throw new BizException(ErrorCode.NOT_FOUND, "复诊不存在");
        }
        mapper.deleteById(id, userId);
    }

    private LocalTime parseTime(String hhmm) {
        return hhmm == null || hhmm.isBlank() ? null : LocalTime.parse(hhmm, HHMM);
    }

    private String generateId(String prefix) {
        long ts = System.currentTimeMillis();
        int rand = ThreadLocalRandom.current().nextInt(100_000, 1_000_000);
        return prefix + "-" + ts + "-" + rand;
    }
}
