package com.levionyx.vitalis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AppointmentRequest {

    @NotBlank(message = "病种 ID 不能为空")
    private String diseaseId;

    @NotNull(message = "复诊日期不能为空")
    private LocalDate date;

    /** HH:mm 格式,可选 */
    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "时间格式应为 HH:mm")
    private String time;

    @Size(max = 64)
    private String hospital;

    @Size(max = 32)
    private String doctor;

    @Size(max = 200, message = "复诊目的不超过 200 字符")
    private String purpose;

    private Boolean completed;

    @Size(max = 500)
    private String note;
}
