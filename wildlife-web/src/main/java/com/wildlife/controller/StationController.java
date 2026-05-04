package com.wildlife.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wildlife.common.result.Result;
import com.wildlife.common.util.JsonUtils;
import com.wildlife.common.util.StationCodeGenerator;
import com.wildlife.dto.LocationDTO;
import com.wildlife.dto.StationDTO;
import com.wildlife.dto.StationMapDTO;
import com.wildlife.entity.CameraDeployment;
import com.wildlife.entity.CameraStation;
import com.wildlife.entity.SurveyProject;
import com.wildlife.mapper.CameraDeploymentMapper;
import com.wildlife.mapper.CameraStationMapper;
import com.wildlife.mapper.SurveyProjectMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stations")
@RequiredArgsConstructor
public class StationController {

    private final CameraStationMapper stationMapper;
    private final SurveyProjectMapper projectMapper;
    private final CameraDeploymentMapper deploymentMapper;

    @PostMapping
    public ResponseEntity<Result<CameraStation>> createStation(@Valid @RequestBody StationDTO dto) {
        SurveyProject project = projectMapper.selectById(dto.getProjectId());
        if (project == null) {
            return ResponseEntity.badRequest()
                    .body(Result.error(400, "项目不存在"));
        }

        int stationCount = stationMapper.countByProjectId(dto.getProjectId());
        String stationCode = dto.getStationCode();
        if (stationCode == null || stationCode.isEmpty()) {
            String projectCode = project.getProjectCode() != null ? project.getProjectCode() : "PRJ";
            String regionCode = project.getRegion() != null ? project.getRegion().substring(0, Math.min(3, project.getRegion().length())).toUpperCase() : "REG";
            stationCode = StationCodeGenerator.generate(projectCode, regionCode, stationCount + 1);
        }

        CameraStation station = new CameraStation();
        station.setProjectId(dto.getProjectId());
        station.setStationCode(stationCode);

        if (dto.getLocation() != null) {
            station.setLocation(JsonUtils.toJson(dto.getLocation()));
        }

        station.setHabitatType(dto.getHabitatType());
        station.setCanopyCover(dto.getCanopyCover());
        station.setDistanceToWater(dto.getDistanceToWater());
        station.setDistanceToRoad(dto.getDistanceToRoad());
        station.setInstallationDate(dto.getInstallationDate());
        station.setCameraModel(dto.getCameraModel());
        station.setCameraHeight(dto.getCameraHeight());
        station.setCameraAngle(dto.getCameraAngle());
        station.setBaitType(dto.getBaitType());
        station.setLureDescription(dto.getLureDescription());
        station.setStatus(dto.getStatus() != null ? dto.getStatus() : com.wildlife.common.enums.StationStatus.ACTIVE);
        station.setLastCheckDate(dto.getLastCheckDate());
        station.setLastImageDate(dto.getLastImageDate());
        station.setNeedsMaintenance(false);
        station.setDeleted(false);

        stationMapper.insert(station);

        return ResponseEntity.ok(Result.success(station));
    }

    @GetMapping("/map")
    public ResponseEntity<Result<List<StationMapDTO>>> getMapStations() {
        List<StationMapDTO> stations = stationMapper.findAllMapStations();
        return ResponseEntity.ok(Result.success(stations));
    }

    @GetMapping
    public ResponseEntity<Result<Page<CameraStation>>> listStations(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) com.wildlife.common.enums.StationStatus status) {
        Page<CameraStation> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<CameraStation> wrapper = new LambdaQueryWrapper<CameraStation>()
                .eq(CameraStation::getDeleted, false)
                .orderByDesc(CameraStation::getCreatedAt);

        if (projectId != null) {
            wrapper.eq(CameraStation::getProjectId, projectId);
        }
        if (status != null) {
            wrapper.eq(CameraStation::getStatus, status);
        }

        Page<CameraStation> result = stationMapper.selectPage(pageObj, wrapper);
        return ResponseEntity.ok(Result.success(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Result<CameraStation>> getStation(@PathVariable Long id) {
        CameraStation station = stationMapper.selectById(id);
        if (station == null || Boolean.TRUE.equals(station.getDeleted())) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Result.success(station));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Result<CameraStation>> updateStation(
            @PathVariable Long id,
            @Valid @RequestBody StationDTO dto) {
        CameraStation existing = stationMapper.selectById(id);
        if (existing == null || Boolean.TRUE.equals(existing.getDeleted())) {
            return ResponseEntity.notFound().build();
        }

        if (dto.getLocation() != null) {
            existing.setLocation(JsonUtils.toJson(dto.getLocation()));
        }
        if (dto.getHabitatType() != null) {
            existing.setHabitatType(dto.getHabitatType());
        }
        if (dto.getCanopyCover() != null) {
            existing.setCanopyCover(dto.getCanopyCover());
        }
        if (dto.getDistanceToWater() != null) {
            existing.setDistanceToWater(dto.getDistanceToWater());
        }
        if (dto.getDistanceToRoad() != null) {
            existing.setDistanceToRoad(dto.getDistanceToRoad());
        }
        if (dto.getCameraModel() != null) {
            existing.setCameraModel(dto.getCameraModel());
        }
        if (dto.getCameraHeight() != null) {
            existing.setCameraHeight(dto.getCameraHeight());
        }
        if (dto.getStatus() != null) {
            existing.setStatus(dto.getStatus());
        }

        stationMapper.updateById(existing);
        return ResponseEntity.ok(Result.success(existing));
    }

    @PostMapping("/{id}/deployments")
    public ResponseEntity<Result<CameraDeployment>> deployCamera(
            @PathVariable Long id,
            @Valid @RequestBody com.wildlife.dto.DeploymentDTO dto) {
        CameraStation station = stationMapper.selectById(id);
        if (station == null || Boolean.TRUE.equals(station.getDeleted())) {
            return ResponseEntity.notFound().build();
        }

        CameraDeployment deployment = new CameraDeployment();
        deployment.setStationId(id);
        deployment.setCameraId(dto.getCameraId());
        deployment.setStartDate(dto.getStartDate());
        deployment.setEndDate(dto.getEndDate());
        deployment.setSdCardCapacityGb(dto.getSdCardCapacityGb());
        deployment.setBatteryType(dto.getBatteryType());
        if (dto.getSettings() != null) {
            deployment.setSettings(JsonUtils.toJson(dto.getSettings()));
        }
        deployment.setStatus(dto.getStatus() != null ? dto.getStatus() : com.wildlife.common.enums.DeploymentStatus.ACTIVE);
        deployment.setDeleted(false);

        deploymentMapper.insert(deployment);
        return ResponseEntity.ok(Result.success(deployment));
    }
}
