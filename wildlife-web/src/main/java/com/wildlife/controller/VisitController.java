package com.wildlife.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wildlife.common.result.Result;
import com.wildlife.common.util.JsonUtils;
import com.wildlife.dto.VisitDTO;
import com.wildlife.entity.CameraStation;
import com.wildlife.entity.StationVisit;
import com.wildlife.mapper.CameraStationMapper;
import com.wildlife.mapper.StationVisitMapper;
import com.wildlife.security.UserPrincipal;
import com.wildlife.service.StationMaintenanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/stations/{stationId}/visits")
@RequiredArgsConstructor
public class VisitController {

    private final StationVisitMapper visitMapper;
    private final CameraStationMapper stationMapper;
    private final StationMaintenanceService maintenanceService;

    @PostMapping
    public ResponseEntity<Result<StationVisit>> recordVisit(
            @PathVariable Long stationId,
            @Valid @RequestBody VisitDTO dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        CameraStation station = stationMapper.selectById(stationId);
        if (station == null || Boolean.TRUE.equals(station.getDeleted())) {
            return ResponseEntity.notFound().build();
        }

        StationVisit visit = new StationVisit();
        visit.setStationId(stationId);
        visit.setVisitDate(dto.getVisitDate() != null ? dto.getVisitDate() : LocalDate.now());
        visit.setVisitorId(principal.getUserId());
        visit.setPurpose(dto.getPurpose());
        visit.setCameraStatus(dto.getCameraStatus());
        visit.setBatteryLevel(dto.getBatteryLevel());
        visit.setSdCardStatus(dto.getSdCardStatus());
        visit.setSdCardUsedGb(dto.getSdCardUsedGb());
        visit.setImagesReplaced(dto.getImagesReplaced());
        visit.setBatteriesReplaced(dto.getBatteriesReplaced());
        visit.setNotes(dto.getNotes());

        if (dto.getWildlifeSigns() != null) {
            visit.setWildlifeSigns(JsonUtils.toJson(dto.getWildlifeSigns()));
        }

        visit.setDeleted(false);
        visitMapper.insert(visit);

        maintenanceService.updateLastCheckDate(stationId, visit.getVisitDate());

        return ResponseEntity.ok(Result.success(visit));
    }

    @GetMapping
    public ResponseEntity<Result<Page<StationVisit>>> listVisits(
            @PathVariable Long stationId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<StationVisit> pageObj = new Page<>(page, size);
        Page<StationVisit> result = visitMapper.selectPage(pageObj,
                new LambdaQueryWrapper<StationVisit>()
                        .eq(StationVisit::getStationId, stationId)
                        .eq(StationVisit::getDeleted, false)
                        .orderByDesc(StationVisit::getVisitDate)
        );
        return ResponseEntity.ok(Result.success(result));
    }

    @GetMapping("/{visitId}")
    public ResponseEntity<Result<StationVisit>> getVisit(
            @PathVariable Long stationId,
            @PathVariable Long visitId) {
        StationVisit visit = visitMapper.selectById(visitId);
        if (visit == null || Boolean.TRUE.equals(visit.getDeleted())
                || !visit.getStationId().equals(stationId)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Result.success(visit));
    }
}
