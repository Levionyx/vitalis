package com.levionyx.vitalis.controller;

import com.levionyx.vitalis.common.ApiResult;
import com.levionyx.vitalis.dto.AppointmentRequest;
import com.levionyx.vitalis.dto.AppointmentResponse;
import com.levionyx.vitalis.entity.Appointment;
import com.levionyx.vitalis.security.CurrentUser;
import com.levionyx.vitalis.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * 复诊日程 CRUD(API.md 第 8 节)。
 */
@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService service;

    @GetMapping
    public ApiResult<List<AppointmentResponse>> list(
            @RequestParam(required = false) String diseaseId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) Boolean completed) {
        List<Appointment> list = service.list(CurrentUser.id(), diseaseId, from, to, completed);
        return ApiResult.ok(list.stream().map(AppointmentResponse::from).toList());
    }

    @GetMapping("/{id}")
    public ApiResult<AppointmentResponse> get(@PathVariable String id) {
        return ApiResult.ok(AppointmentResponse.from(service.get(CurrentUser.id(), id)));
    }

    @PostMapping
    public ApiResult<AppointmentResponse> create(@Valid @RequestBody AppointmentRequest req) {
        return ApiResult.ok(AppointmentResponse.from(service.create(CurrentUser.id(), req)));
    }

    @PutMapping("/{id}")
    public ApiResult<AppointmentResponse> update(@PathVariable String id,
                                                 @Valid @RequestBody AppointmentRequest req) {
        return ApiResult.ok(AppointmentResponse.from(service.update(CurrentUser.id(), id, req)));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable String id) {
        service.delete(CurrentUser.id(), id);
        return ApiResult.ok();
    }
}
